package com.example.volunteerplatform.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.volunteerplatform.common.BusinessException;
import com.example.volunteerplatform.entity.Activity;
import com.example.volunteerplatform.mapper.ActivityMapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;

@Slf4j
@Service
public class ActivityService {
    @Autowired
    private ActivityMapper activityMapper;
    @Autowired
    private StringRedisTemplate redis;
    @Autowired
    private ObjectMapper objectMapper;

    private static final String KEY_PREFIX = "activity:";
    private static final Duration TTL = Duration.ofMinutes(10);
    public Activity getById(Long id) {
        String key = KEY_PREFIX +id;
        String json = redis.opsForValue().get(key);
        if (json != null) {
            if("NULL".equals(json)){
                throw new BusinessException("活动不存在");
            }
            try {
                return objectMapper.readValue(json, Activity.class);   // 命中
            } catch (JsonProcessingException e) {
                redis.delete(key);                                     // 脏数据，删掉重来
            }
        }

        Activity a = activityMapper.selectById(id);
        if (a == null) {
            redis.opsForValue().set(key,"NULL",Duration.ofMinutes(1));
            throw new BusinessException("活动不存在");
        }

        try {
            redis.opsForValue().set(key, objectMapper.writeValueAsString(a), TTL);
        } catch (JsonProcessingException e) {
            log.warn("缓存写入失败", e);        // 缓存失败不能影响主流程
        }

        return a;
    }
    @Transactional(rollbackFor = Exception.class)
    public void update(Activity activity) {
        Long id =activity.getId();
        Activity exist = activityMapper.selectById(id);
        if(exist==null){
            throw new BusinessException("活动不存在");
        }
        activityMapper.updateById(activity);
        redis.delete(KEY_PREFIX+id);
    }

    public IPage<Activity> page(long current, long size, Integer status){
        Page<Activity> page = new Page<>(current,size);
        LambdaQueryWrapper<Activity> wrapper = new LambdaQueryWrapper<Activity>().eq(status!=null,Activity::getStatus,status)
                .orderByDesc(Activity::getStartTime);
        return activityMapper.selectPage(page,wrapper);
    }
}
