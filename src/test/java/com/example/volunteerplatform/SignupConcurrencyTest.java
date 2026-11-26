package com.example.volunteerplatform;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.example.volunteerplatform.common.BusinessException;
import com.example.volunteerplatform.entity.Activity;
import com.example.volunteerplatform.entity.Registration;
import com.example.volunteerplatform.mapper.ActivityMapper;
import com.example.volunteerplatform.mapper.RegistrationMapper;
import com.example.volunteerplatform.service.RegistrationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

@SpringBootTest
class SignupConcurrencyTest {

    @Autowired private RegistrationService registrationService;
    @Autowired private RegistrationMapper registrationMapper;
    @Autowired private ActivityMapper activityMapper;

    private static final long ACTIVITY_ID = 2L;

    // ↓↓↓ 新增：每个测试方法执行前自动跑
    @BeforeEach
    void setUp() {
        registrationMapper.delete(
                new QueryWrapper<Registration>().eq("activity_id", ACTIVITY_ID));

        activityMapper.update(null,
                new UpdateWrapper<Activity>()
                        .eq("id", ACTIVITY_ID)
                        .set("current_count", 0));
    }
    // ↑↑↑

    @Test
    void concurrentSignup() throws Exception {
        int threads = 50;

        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(threads);

        AtomicInteger success = new AtomicInteger();
        AtomicInteger full = new AtomicInteger();
        AtomicInteger other = new AtomicInteger();

        for (int i = 1; i <= threads; i++) {
            long volunteerId = i;
            pool.submit(() -> {
                try {
                    start.await();
                    registrationService.signup(ACTIVITY_ID, volunteerId);
                    success.incrementAndGet();
                } catch (BusinessException e) {
                    if ("名额已满".equals(e.getMessage())) full.incrementAndGet();
                    else other.incrementAndGet();
                } catch (Exception e) {
                    other.incrementAndGet();
                } finally {
                    done.countDown();
                }
            });
        }

        start.countDown();
        done.await(60, TimeUnit.SECONDS);
        pool.shutdown();

        System.out.println("成功=" + success + " 名额满=" + full + " 其他=" + other);
    }
}