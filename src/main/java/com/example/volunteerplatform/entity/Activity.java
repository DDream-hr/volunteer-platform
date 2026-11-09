package com.example.volunteerplatform.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("activity")                 // ← 类上方；表名和类名一致时可以省略
public class Activity {

    @TableId(type = IdType.AUTO)       // ← 主键字段上方
    private Long id;

    private String title;
    private String content;
    private String location;

    private LocalDateTime signupStart;
    private LocalDateTime signupEnd;
    private LocalDateTime startTime;
    private LocalDateTime endTime;

    private Integer maxVolunteers;
    private Integer currentCount;
    private Integer status;
    private Long organizerId;

    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    @TableLogic                        // ← 逻辑删除字段上方
    private Integer deleted;
}
