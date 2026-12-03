package com.example.volunteerplatform.vo;

import com.example.volunteerplatform.entity.Volunteer;
import lombok.Data;

import java.time.LocalDateTime;

/** 志愿者对外视图：只暴露该给前端看的字段 */
@Data
public class VolunteerVO {
    private Long id;
    private String username;
    private String realName;
    private String phone;        // 已脱敏
    private String skillTags;
    private Integer totalHours;
    private Integer status;
    private LocalDateTime createTime;

    public static VolunteerVO from(Volunteer v) {
        VolunteerVO vo = new VolunteerVO();
        vo.setId(v.getId());
        vo.setUsername(v.getUsername());
        vo.setRealName(v.getRealName());
        vo.setPhone(maskPhone(v.getPhone()));
        vo.setSkillTags(v.getSkillTags());
        vo.setTotalHours(v.getTotalHours());
        vo.setStatus(v.getStatus());
        vo.setCreateTime(v.getCreateTime());
        return vo;
    }

    /** 13812345678 → 138****5678 */
    private static String maskPhone(String phone) {
        if (phone == null || phone.length() < 7) {
            return phone;
        }
        return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4);
    }
}