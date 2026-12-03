package com.example.volunteerplatform.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.volunteerplatform.common.BusinessException;
import com.example.volunteerplatform.common.UserContext;
import com.example.volunteerplatform.dto.ActivityUpdateDTO;
import com.example.volunteerplatform.entity.Activity;
import com.example.volunteerplatform.mapper.ActivityMapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.Duration;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;

@Slf4j
@Service
public class ActivityService {

    private static final String KEY_PREFIX = "activity:";
    private static final Duration TTL = Duration.ofMinutes(10);

    @Autowired
    private ActivityMapper activityMapper;
    @Autowired
    private StringRedisTemplate redis;
    @Autowired
    private ObjectMapper objectMapper;

    public Activity getById(Long id) {
        String key = cacheKey(id);

        // ① 读缓存失败只降级，不影响主流程
        String json = null;
        try {
            json = redis.opsForValue().get(key);
        } catch (Exception e) {
            log.warn("Redis 读取失败，降级查库 key={}", key, e);
        }

        if ("NULL".equals(json)) {
            throw new BusinessException("活动不存在");      // 空值哨兵，防穿透
        }
        if (json != null) {
            try {
                return objectMapper.readValue(json, Activity.class);
            } catch (JsonProcessingException e) {
                log.warn("缓存脏数据，删除后回源 key={}", key, e);
                safeDelete(key);
            }
        }

        Activity a = activityMapper.selectById(id);
        if (a == null) {
            cachePut(key, "NULL", Duration.ofMinutes(1));
            throw new BusinessException("活动不存在");
        }

        try {
            String value = objectMapper.writeValueAsString(a);
            // ② 加随机抖动，避免同一批 key 同时过期（防雪崩）
            Duration ttl = TTL.plusSeconds(ThreadLocalRandom.current().nextLong(120));
            cachePut(key, value, ttl);
        } catch (JsonProcessingException e) {
            log.warn("活动序列化失败 id={}", id, e);
        }
        return a;
    }

    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, ActivityUpdateDTO dto) {
        Activity exist = activityMapper.selectById(id);
        if (exist == null) {
            throw new BusinessException("活动不存在");
        }
        if (!Objects.equals(exist.getOrganizerId(), UserContext.get())) {
            throw new BusinessException("无权修改该活动");
        }
        if (!dto.getSignupStart().isBefore(dto.getSignupEnd())) {
            throw new BusinessException("报名开始时间必须早于报名截止时间");
        }
        if (dto.getSignupEnd().isAfter(dto.getStartTime())) {
            throw new BusinessException("报名截止时间不能晚于活动开始时间");
        }
        if (!dto.getStartTime().isBefore(dto.getEndTime())) {
            throw new BusinessException("活动开始时间必须早于活动结束时间");
        }
        int currentCount = exist.getCurrentCount() == null ? 0 : exist.getCurrentCount();
        if (dto.getMaxVolunteers() < currentCount) {
            throw new BusinessException("招募名额不能小于已报名人数：" + currentCount);
        }

        Activity patch = new Activity();
        patch.setId(id);
        patch.setTitle(dto.getTitle());
        patch.setContent(dto.getContent());
        patch.setLocation(dto.getLocation());
        patch.setSignupStart(dto.getSignupStart());
        patch.setSignupEnd(dto.getSignupEnd());
        patch.setStartTime(dto.getStartTime());
        patch.setEndTime(dto.getEndTime());
        patch.setMaxVolunteers(dto.getMaxVolunteers());
        activityMapper.updateById(patch);

        evictCache(id);          // ③ 改成「提交后删」
    }

    public IPage<Activity> page(long current, long size, Integer status) {
        Page<Activity> page = new Page<>(current, size);
        LambdaQueryWrapper<Activity> wrapper = new LambdaQueryWrapper<Activity>()
                .eq(status != null, Activity::getStatus, status)
                .orderByDesc(Activity::getStartTime);
        return activityMapper.selectPage(page, wrapper);
    }

    /**
     * 删除活动缓存。
     * 在事务中调用时，注册到事务提交之后再删——避免「删完又被旧值写回」。
     * 不在事务中调用时，立即删除。
     */
    public void evictCache(Long id) {
        String key = cacheKey(id);
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    safeDelete(key);
                }
            });
        } else {
            safeDelete(key);
        }
    }

    private String cacheKey(Long id) {
        return KEY_PREFIX + id;
    }

    /** 写缓存失败只记日志：缓存是加速器，不是必经之路 */
    private void cachePut(String key, String value, Duration ttl) {
        try {
            redis.opsForValue().set(key, value, ttl);
        } catch (Exception e) {
            log.warn("Redis 写入失败 key={}", key, e);
        }
    }

    private void safeDelete(String key) {
        try {
            redis.delete(key);
        } catch (Exception e) {
            log.warn("Redis 删除失败 key={}", key, e);
        }
    }
}