package com.example.volunteerplatform.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.volunteerplatform.common.BusinessException;
import com.example.volunteerplatform.common.JwtUtil;
import com.example.volunteerplatform.dto.VolunteerRegisterDTO;
import com.example.volunteerplatform.entity.Volunteer;
import com.example.volunteerplatform.mapper.VolunteerMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.volunteerplatform.common.PageVO;
import com.example.volunteerplatform.vo.VolunteerVO;


@Service
public class VolunteerService {
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private VolunteerMapper volunteerMapper;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    public String login(String username, String password){
        Volunteer volunteer = volunteerMapper.selectOne(
                new QueryWrapper<Volunteer>().eq("username", username));
        if(volunteer==null) throw new BusinessException("用户名或密码错误");
        if(!passwordEncoder.matches(password,volunteer.getPassword())) throw new BusinessException("用户名或密码错误");
        if(volunteer.getStatus()==null || volunteer.getStatus()==0) throw new BusinessException("账号被禁用");
        return jwtUtil.generate(volunteer.getId());
    }

    public PageVO<VolunteerVO> page(long current, long size) {
        Page<Volunteer> page = new Page<>(current, size);
        Page<Volunteer> result = volunteerMapper.selectPage(page,
                new LambdaQueryWrapper<Volunteer>().orderByDesc(Volunteer::getId));
        return PageVO.of(result.convert(VolunteerVO::from));
    }
    public void register(VolunteerRegisterDTO dto){
        Long count = volunteerMapper.selectCount(
                new QueryWrapper<Volunteer>().eq("username", dto.getUsername()));
        if (count > 0) {
            throw new BusinessException("用户名已存在");     // ← 原来 return Result.error
        }

        Volunteer volunteer = new Volunteer();
        volunteer.setUsername(dto.getUsername());
        volunteer.setPassword(passwordEncoder.encode(dto.getPassword()));
        volunteer.setRealName(dto.getRealName());
        volunteer.setPhone(dto.getPhone());

        volunteerMapper.insert(volunteer);

    }

}


