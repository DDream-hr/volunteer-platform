package com.example.volunteerplatform.controller;

import com.example.volunteerplatform.common.BusinessException;
import com.example.volunteerplatform.common.Result;
import com.example.volunteerplatform.common.UserContext;
import com.example.volunteerplatform.service.RegistrationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/activity")
public class RegistrationController {
    @Autowired
    private RegistrationService registrationService;
    @PostMapping("/{id}/signup")
    public Result<Void> signup(@PathVariable Long id) {        // ← 去掉了 @RequestParam volunteerId
        Long volunteerId = UserContext.get();                  // ← 从 ThreadLocal 取
        if (volunteerId == null) {
            throw new BusinessException("未登录");
        }
        registrationService.signup(id, volunteerId);
        return Result.success(null);
    }
}

