package com.example.volunteerplatform;

import com.example.volunteerplatform.common.BusinessException;
import com.example.volunteerplatform.service.RegistrationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

@SpringBootTest
class SignupConcurrencyTest {

    @Autowired
    private RegistrationService registrationService;

    @Test
    void concurrentSignup() throws Exception {
        int threads = 50;
        long activityId = 2;          // 活动 id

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
                    start.await();                                  // 全部卡在这
                    registrationService.signup(activityId, volunteerId);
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

        start.countDown();                                   // 50 个一起
        done.await(60, TimeUnit.SECONDS);
        pool.shutdown();

        System.out.println("成功=" + success + " 名额满=" + full + " 其他=" + other);
    }
}