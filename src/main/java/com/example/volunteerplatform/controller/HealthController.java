package com.example.volunteerplatform.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import com.example.volunteerplatform.common.Result;

@RestController

public class HealthController {
    @GetMapping("/hello")
    public Result<String> hello(){
        return Result.success("后端正在运行");
    }
}
