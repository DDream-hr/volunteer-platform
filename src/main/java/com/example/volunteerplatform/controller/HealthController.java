package com.example.volunteerplatform.controller;

import com.example.volunteerplatform.common.Public;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import com.example.volunteerplatform.common.Result;
@Public
@RestController

public class HealthController {
    @GetMapping("/hello")
    public Result<String> hello(){
        return Result.success("后端正在运行");
    }
}
