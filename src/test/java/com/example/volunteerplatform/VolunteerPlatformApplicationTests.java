package com.example.volunteerplatform;

import com.example.volunteerplatform.entity.Volunteer;
import com.example.volunteerplatform.mapper.VolunteerMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

@SpringBootTest
class VolunteerPlatformApplicationTests {

    @Autowired
    private VolunteerMapper volunteerMapper;

    @Test
    void testDatabaseConnection() {
        List<Volunteer> volunteers = volunteerMapper.selectList(null);
        System.out.println("查询到 " + volunteers.size() + " 条志愿者记录");
    }
}