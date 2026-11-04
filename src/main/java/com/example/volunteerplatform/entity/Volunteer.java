package com.example.volunteerplatform.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Volunteer {
    private Long id;
    private String username;
    private String password;
    private String realName;
    private String phone;
    private String skillTags;
    private Integer totalHours;
    private Integer status;
    private LocalDateTime createTime;

}
