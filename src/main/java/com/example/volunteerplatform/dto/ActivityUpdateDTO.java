package com.example.volunteerplatform.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

/** 活动更新入参：只允许改这些字段，其它一律由服务端控制 */
@Data
public class ActivityUpdateDTO {

    @NotBlank(message = "标题不能为空")
    @Size(max = 128, message = "标题最长 128 字")
    private String title;

    @Size(max = 5000, message = "详情最长 5000 字")
    private String content;

    @Size(max = 256, message = "地点最长 256 字")
    private String location;

    @NotNull(message = "报名开始时间不能为空")
    private LocalDateTime signupStart;

    @NotNull(message = "报名截止时间不能为空")
    private LocalDateTime signupEnd;

    @NotNull(message = "活动开始时间不能为空")
    private LocalDateTime startTime;

    @NotNull(message = "活动结束时间不能为空")
    private LocalDateTime endTime;

    @NotNull(message = "招募名额不能为空")
    @Min(value = 1, message = "招募名额至少为 1")
    private Integer maxVolunteers;
}