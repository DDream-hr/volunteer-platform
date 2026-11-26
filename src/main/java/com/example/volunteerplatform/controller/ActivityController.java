package com.example.volunteerplatform.controller;

import com.example.volunteerplatform.common.PageVO;
import com.example.volunteerplatform.common.Result;
import com.example.volunteerplatform.entity.Activity;
import com.example.volunteerplatform.service.ActivityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/activity")
public class ActivityController {
    @Autowired
    private ActivityService activityService;

    @GetMapping("/list")
    public Result<PageVO<Activity>> list(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) Integer status) {

        if (size > 100) size = 100;
        return Result.success(PageVO.of(activityService.page(current, size, status)));
    }
    @GetMapping("/{id}")
    public Result<Activity> detail(@PathVariable Long id) {
        return Result.success(activityService.getById(id));
    }
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Activity activity) {
        activity.setId(id);
        activityService.update(activity);
        return Result.success(null);
    }
}
