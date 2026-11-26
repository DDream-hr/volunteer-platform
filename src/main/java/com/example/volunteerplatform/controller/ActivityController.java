package com.example.volunteerplatform.controller;

import com.example.volunteerplatform.common.PageVO;
import com.example.volunteerplatform.common.Public;      // ← 补这行
import com.example.volunteerplatform.common.Result;
import com.example.volunteerplatform.entity.Activity;
import com.example.volunteerplatform.service.ActivityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.example.volunteerplatform.dto.ActivityUpdateDTO;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/activity")
public class ActivityController {

    @Autowired
    private ActivityService activityService;

    @Public                                               // ← 第 1 处
    @GetMapping("/list")
    public Result<PageVO<Activity>> list(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) Integer status) {

        current = Math.max(current, 1);
        size = Math.min(Math.max(size, 1), 100);
        return Result.success(PageVO.of(activityService.page(current, size, status)));
    }

    @Public                                               // ← 第 2 处
    @GetMapping("/{id}")
    public Result<Activity> detail(@PathVariable Long id) {
        return Result.success(activityService.getById(id));
    }

    // ⚠️ 这里不加 @Public，这个接口必须登录才能调
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody ActivityUpdateDTO dto) {
        activityService.update(id, dto);
        return Result.success(null);
    }
}