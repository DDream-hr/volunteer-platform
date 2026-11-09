package com.example.volunteerplatform.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.volunteerplatform.common.BusinessException;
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

    public void register(VolunteerRegisterDTO dto){
        Long count = volunteerMapper.selectCount(
                new QueryWrapper<Volunteer>().eq("username", dto.getUsername()));
        if (count > 0) {
            throw new BusinessException("用户名已存在");     // ← 原来 return Result.error
        }

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        Volunteer volunteer = new Volunteer();
        volunteer.setUsername(dto.getUsername());
        volunteer.setPassword(encoder.encode(dto.getPassword()));
        volunteer.setRealName(dto.getRealName());
        volunteer.setPhone(dto.getPhone());

        volunteerMapper.insert(volunteer);

    }

}


