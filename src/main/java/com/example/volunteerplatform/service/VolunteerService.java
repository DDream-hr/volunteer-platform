package com.example.volunteerplatform.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.volunteerplatform.common.BusinessException;
import com.example.volunteerplatform.common.JwtUtil;
import com.example.volunteerplatform.common.PageVO;
import com.example.volunteerplatform.dto.VolunteerRegisterDTO;
import com.example.volunteerplatform.entity.Volunteer;
import com.example.volunteerplatform.mapper.VolunteerMapper;
import com.example.volunteerplatform.vo.VolunteerVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class VolunteerService {

    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private VolunteerMapper volunteerMapper;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public String login(String username, String password) {
        Volunteer volunteer = findByUsername(username);
        // 用户不存在和密码错误返回同一句话：别告诉攻击者「这个账号存在」
        if (volunteer == null || !passwordEncoder.matches(password, volunteer.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }
        if (volunteer.getStatus() == null || volunteer.getStatus() != 1) {
            throw new BusinessException("账号不可用");
        }
        return jwtUtil.generate(volunteer.getId());
    }

    public PageVO<VolunteerVO> page(long current, long size) {
        Page<Volunteer> page = new Page<>(current, size);
        Page<Volunteer> result = volunteerMapper.selectPage(page,
                new LambdaQueryWrapper<Volunteer>().orderByDesc(Volunteer::getId));
        return PageVO.of(result.convert(VolunteerVO::from));
    }

    public void register(VolunteerRegisterDTO dto) {
        Volunteer volunteer = new Volunteer();
        volunteer.setUsername(dto.getUsername());
        volunteer.setPassword(passwordEncoder.encode(dto.getPassword()));
        volunteer.setRealName(dto.getRealName());
        volunteer.setPhone(dto.getPhone());
        volunteer.setTotalHours(0);                    // ← 显式给初值
        volunteer.setStatus(1);
        volunteer.setCreateTime(LocalDateTime.now());

        try {
            volunteerMapper.insert(volunteer);
        } catch (DuplicateKeyException e) {
            // 「先查后插」之间有并发窗口，唯一索引才是最终防线
            throw new BusinessException("用户名已存在");
        }
    }

    /** 只取一条，避免数据有重复时 selectOne 抛 TooManyResultsException */
    private Volunteer findByUsername(String username) {
        List<Volunteer> list = volunteerMapper.selectList(
                new QueryWrapper<Volunteer>().eq("username", username).last("LIMIT 1"));
        return list.isEmpty() ? null : list.get(0);
    }
}

