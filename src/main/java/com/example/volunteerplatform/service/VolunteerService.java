package com.example.volunteerplatform.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.volunteerplatform.common.Result;
import com.example.volunteerplatform.dto.VolunteerRegisterDTO;
import com.example.volunteerplatform.entity.Volunteer;
import com.example.volunteerplatform.mapper.VolunteerMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VolunteerService {
    @Autowired
    private VolunteerMapper volunteerMapper;

    public List<Volunteer> list(){
        return volunteerMapper.selectList(null);
    }

    public Result register(VolunteerRegisterDTO dto){
        QueryWrapper<Volunteer> wrapper = new QueryWrapper<>();
        wrapper.eq("username",dto.getUsername());
        Long count =volunteerMapper.selectCount(wrapper);
        if(count>0){
            return Result.error("用户名已存在");
        }

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String encodedPassword = encoder.encode(dto.getPassword());

        Volunteer volunteer = new Volunteer();
        volunteer.setUsername(dto.getUsername());
        volunteer.setPassword(encodedPassword);
        volunteer.setRealName(dto.getRealName());
        volunteer.setPhone(dto.getPhone());

        volunteerMapper.insert(volunteer);

        return Result.success(null);
    }

}


