package com.example.volunteerplatform;

import com.example.volunteerplatform.service.ActivityService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.StringRedisTemplate;

@SpringBootTest
class ActivityCacheBenchmarkTest {

    @Autowired
    private ActivityService activityService;

    @Autowired
    private StringRedisTemplate redis;

    @Test
    void benchmark() {
        long id = 1L;
        String key = "activity:" + id;
        int n = 1000;

        // ---------- 有缓存 ----------
        redis.delete(key);
        activityService.getById(id);            // 预热，让缓存里有数据

        long t1 = System.nanoTime();
        for (int i = 0; i < n; i++) {
            activityService.getById(id);
        }
        long cachedNs = System.nanoTime() - t1;

        // ---------- 无缓存 ----------
        long t2 = System.nanoTime();
        for (int i = 0; i < n; i++) {
            redis.delete(key);                  // 每次删缓存，强制查库
            activityService.getById(id);
        }
        long uncachedNs = System.nanoTime() - t2;

        System.out.printf("有缓存: 总 %d ms, 平均 %.3f ms/次%n",
                cachedNs / 1_000_000, cachedNs / 1_000_000.0 / n);
        System.out.printf("无缓存: 总 %d ms, 平均 %.3f ms/次%n",
                uncachedNs / 1_000_000, uncachedNs / 1_000_000.0 / n);
        System.out.printf("提升: %.1f 倍%n", uncachedNs / (double) cachedNs);
    }
}
