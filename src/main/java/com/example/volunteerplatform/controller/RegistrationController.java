package com.example.volunteerplatform.controller;

import com.example.volunteerplatform.common.Result;
import com.example.volunteerplatform.service.RegistrationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/activity")
public class RegistrationController {
    @Autowired
    private RegistrationService registrationService;
    @PostMapping("/{id}/signup")
    public Result<Void> signup(@PathVariable Long id, @RequestParam Long volunteerId) {
        registrationService.signup(id, volunteerId);
        return Result.success(null);
    }
}

