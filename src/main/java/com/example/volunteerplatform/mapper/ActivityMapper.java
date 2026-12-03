package com.example.volunteerplatform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.volunteerplatform.entity.Activity;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

public interface ActivityMapper extends BaseMapper<Activity> {
    @Update("UPDATE activity SET current_count = current_count + 1, update_time = NOW() " +
            "WHERE id = #{id} AND deleted = 0 AND current_count < max_volunteers")
    int increaseCount(@Param("id") Long id);
}
