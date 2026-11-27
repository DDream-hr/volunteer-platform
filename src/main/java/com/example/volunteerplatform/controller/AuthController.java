package com.example.volunteerplatform.controller;

import com.example.volunteerplatform.common.Public;
import com.example.volunteerplatform.common.Result;
import com.example.volunteerplatform.dto.LoginDTO;
import com.example.volunteerplatform.service.VolunteerService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private VolunteerService volunteerService;

    @Public
    @PostMapping("/login")
    public Result<Map<String, String>> login(@Valid @RequestBody LoginDTO dto) {
        String token = volunteerService.login(dto.getUsername(), dto.getPassword());
        return Result.success(Map.of("token", token));
    }
}
