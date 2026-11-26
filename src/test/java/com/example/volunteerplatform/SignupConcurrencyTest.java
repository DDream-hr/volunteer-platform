package com.example.volunteerplatform;

import com.example.volunteerplatform.common.BusinessException;
import com.example.volunteerplatform.entity.Activity;
import com.example.volunteerplatform.mapper.ActivityMapper;
import com.example.volunteerplatform.service.RegistrationService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.LocalDateTime;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class SignupConcurrencyTest {

    private static final int SLOTS   = 10;   // 名额
    private static final int THREADS = 50;   // 并发请求数

    @Autowired private RegistrationService registrationService;
    @Autowired private ActivityMapper activityMapper;
    @Autowired private JdbcTemplate jdbc;

    private Long activityId;

    @BeforeEach
    void setUp() {
        // 自己造一条测试活动，不依赖开发库里的任何数据
        Activity a = new Activity();
        a.setTitle("并发报名测试");
        a.setContent("自动化测试数据");
        a.setLocation("线上");
        a.setSignupStart(LocalDateTime.now().minusDays(1));
        a.setSignupEnd(LocalDateTime.now().plusDays(1));
        a.setStartTime(LocalDateTime.now().plusDays(2));
        a.setEndTime(LocalDateTime.now().plusDays(3));
        a.setMaxVolunteers(SLOTS);
        a.setCurrentCount(0);
        a.setStatus(1);
        a.setOrganizerId(1L);
        a.setDeleted(0);
        activityMapper.insert(a);
        activityId = a.getId();
    }

    @AfterEach
    void tearDown() {
        // @TableLogic 会把 delete 变成 UPDATE，物理删必须走原生 SQL
        jdbc.update("DELETE FROM registration WHERE activity_id = ?", activityId);
        jdbc.update("DELETE FROM activity WHERE id = ?", activityId);
    }

    @Test
    void concurrentSignup_shouldNotOversell() throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(THREADS);
        CountDownLatch start = new CountDownLatch(1);   // 让所有线程同时起跑
        CountDownLatch done  = new CountDownLatch(THREADS);

        AtomicInteger success = new AtomicInteger();
        AtomicInteger full    = new AtomicInteger();
        AtomicInteger other   = new AtomicInteger();

        for (long i = 1; i <= THREADS; i++) {
            long volunteerId = 900_000 + i;   // 远离真实数据的 id，不依赖 volunteer 表
            pool.submit(() -> {
                try {
                    start.await();
                    registrationService.signup(activityId, volunteerId);
                    success.incrementAndGet();
                } catch (BusinessException e) {
                    if ("名额已满".equals(e.getMessage())) {
                        full.incrementAndGet();
                    } else {
                        other.incrementAndGet();
                    }
                } catch (Exception e) {
                    other.incrementAndGet();
                } finally {
                    done.countDown();
                }
            });
        }

        start.countDown();   // 发令枪
        assertTrue(done.await(60, TimeUnit.SECONDS), "并发报名超时，疑似死锁");
        pool.shutdown();
        assertTrue(pool.awaitTermination(10, TimeUnit.SECONDS));

        // ① 不该出现其它异常
        assertEquals(0, other.get(), "出现了非预期异常");
        // ② 每个请求要么成功要么名额满
        assertEquals(THREADS, success.get() + full.get(), "结果既不是成功也不是名额满");
        // ③ 成功数必须正好等于名额
        assertEquals(SLOTS, success.get(), "成功人数不等于名额");

        // ④ 计数器不能超卖
        Activity after = activityMapper.selectById(activityId);
        assertEquals(SLOTS, after.getCurrentCount(), "current_count 超卖");

        // ⑤ 失败请求必须回滚：报名行数也要等于名额
        Long rows = jdbc.queryForObject(
                "SELECT COUNT(*) FROM registration WHERE activity_id = ?", Long.class, activityId);
        assertEquals((long) SLOTS, rows, "报名记录数不等于名额，说明失败请求没有回滚");
    }
}