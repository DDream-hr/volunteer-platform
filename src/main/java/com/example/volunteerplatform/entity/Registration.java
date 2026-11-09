package com.example.volunteerplatform.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

    @Data
    @TableName("registration")
    public class Registration {
        @TableId(type = IdType.AUTO)
        private Long id;
        private Long volunteerId;
        private Long activityId;
        private Integer status;
        private LocalDateTime applyTime;
        private LocalDateTime auditTime;
    }

