package com.example.volunteerplatform.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.volunteerplatform.common.BusinessException;
import com.example.volunteerplatform.common.UserContext;
import com.example.volunteerplatform.entity.Activity;
import com.example.volunteerplatform.mapper.ActivityMapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.volunteerplatform.dto.ActivityUpdateDTO;
import java.util.Objects;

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
    public void update(Long id, ActivityUpdateDTO dto) {
        Activity exist = activityMapper.selectById(id);
        if (exist == null) {
            throw new BusinessException("活动不存在");
        }
        // ① 归属校验：只有发布者本人能改
        if (!Objects.equals(exist.getOrganizerId(), UserContext.get())) {
            throw new BusinessException("无权修改该活动");
        }
        // ② 时间线校验
        if (!dto.getSignupStart().isBefore(dto.getSignupEnd())) {
            throw new BusinessException("报名开始时间必须早于报名截止时间");
        }
        if (dto.getSignupEnd().isAfter(dto.getStartTime())) {
            throw new BusinessException("报名截止时间不能晚于活动开始时间");
        }
        if (!dto.getStartTime().isBefore(dto.getEndTime())) {
            throw new BusinessException("活动开始时间必须早于活动结束时间");
        }
        // ③ 名额不能少于已经报名的人数
        int currentCount = exist.getCurrentCount() == null ? 0 : exist.getCurrentCount();
        if (dto.getMaxVolunteers() < currentCount) {
            throw new BusinessException("招募名额不能小于已报名人数：" + currentCount);
        }

        // ④ 只把白名单字段拷进新对象，避免把客户端传来的其它字段带进 SQL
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

        redis.delete(KEY_PREFIX + id);   // 第 5 步会换成「提交后再删」
    }

    public IPage<Activity> page(long current, long size, Integer status){
        Page<Activity> page = new Page<>(current,size);
        LambdaQueryWrapper<Activity> wrapper = new LambdaQueryWrapper<Activity>().eq(status!=null,Activity::getStatus,status)
                .orderByDesc(Activity::getStartTime);
        return activityMapper.selectPage(page,wrapper);
    }
}
