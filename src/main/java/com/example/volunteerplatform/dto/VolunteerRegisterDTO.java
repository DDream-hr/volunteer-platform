package com.example.volunteerplatform.dto;

import lombok.Data;

@Data
public class VolunteerRegisterDTO {
    private String username;
    private String password;
    private String realName;
    private String phone;
}
