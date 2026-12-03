package com.example.volunteerplatform.service;

import com.example.volunteerplatform.common.BusinessException;
import com.example.volunteerplatform.entity.Activity;
import com.example.volunteerplatform.entity.Registration;
import com.example.volunteerplatform.mapper.ActivityMapper;
import com.example.volunteerplatform.mapper.RegistrationMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class RegistrationService {

    @Autowired
    private ActivityMapper activityMapper;
    @Autowired
    private RegistrationMapper registrationMapper;
    @Autowired
    private ActivityService activityService;

    @Transactional(rollbackFor = Exception.class)
    public void signup(Long activityId, Long volunteerId) {
        Activity activity = activityMapper.selectById(activityId);
        if(activity==null) throw new BusinessException("活动不存在") ;
        Integer status = activity.getStatus();
        if(status==null || status!=1) throw new BusinessException("活动未开放报名");
        LocalDateTime now = LocalDateTime.now();
        if(activity.getSignupEnd()==null ||activity.getSignupStart()==null) throw new BusinessException ("不能报名");
        if(now.isAfter(activity.getSignupEnd()) || now.isBefore(activity.getSignupStart())) throw new BusinessException ("活动不在报名时间");
        Registration registration = new Registration();
        registration.setActivityId(activityId);
        registration.setVolunteerId(volunteerId);
        registration.setStatus(0);
        try {
            registrationMapper.insert(registration);
        }catch (DuplicateKeyException e){
            throw new BusinessException ("你已报名");
        }
        int rows = activityMapper.increaseCount(activityId);
        if(rows == 0){
            throw new BusinessException("名额已满");
        }
        activityService.evictCache(activityId);
    }
}
