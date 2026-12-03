package com.example.volunteerplatform.controller;

import com.example.volunteerplatform.common.Public;
import com.example.volunteerplatform.common.Result;
import com.example.volunteerplatform.dto.VolunteerRegisterDTO;
import com.example.volunteerplatform.service.VolunteerService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.example.volunteerplatform.common.PageVO;
import com.example.volunteerplatform.vo.VolunteerVO;

import java.util.List;

@RestController
@RequestMapping("/volunteer")
public class VolunteerController {
    @Autowired
    private VolunteerService volunteerService;
    @GetMapping("/list")
    public Result<PageVO<VolunteerVO>> list(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size) {
        current = Math.max(current, 1);
        size = Math.min(Math.max(size, 1), 100);
        return Result.success(volunteerService.page(current, size));
    }

    @Public
    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody VolunteerRegisterDTO dto) {
        volunteerService.register(dto);
        return Result.success(null);
    }


}
