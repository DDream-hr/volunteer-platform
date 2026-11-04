package com.example.volunteerplatform.controller;

import com.example.volunteerplatform.common.Result;
import com.example.volunteerplatform.dto.VolunteerRegisterDTO;
import com.example.volunteerplatform.entity.Volunteer;
import com.example.volunteerplatform.service.VolunteerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/volunteer")
public class VolunteerController {
    @Autowired
    private VolunteerService volunteerService;
    @GetMapping("/list")
    public Result<List<Volunteer>> list(){
        List<Volunteer> volunteers = volunteerService.list();
        return Result.success(volunteers);
    }

    @PostMapping("/register")
    public Result register(@RequestBody VolunteerRegisterDTO dto) {
        return volunteerService.register(dto);
    }


}
