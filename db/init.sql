-- =============================================================
-- 志愿者服务平台 · 数据库初始化脚本
-- 用法：mysql -u root -p volunteer_platform < db/init.sql
-- 约定：不写 CREATE DATABASE / USE，库名由调用方指定
--      全部 IF NOT EXISTS，重复执行不报错
-- =============================================================

CREATE TABLE IF NOT EXISTS `volunteer` (
                                           `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
                                           `username`    VARCHAR(64)  NOT NULL COMMENT '账号',
    `password`    VARCHAR(128) NOT NULL COMMENT 'BCrypt 哈希，非明文',
    `real_name`   VARCHAR(64)  DEFAULT NULL COMMENT '姓名',
    `phone`       VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
    `skill_tags`  VARCHAR(256) DEFAULT NULL COMMENT '技能标签',
    `total_hours` INT          DEFAULT 0 COMMENT '累计服务时长',
    `status`      TINYINT      DEFAULT 1 COMMENT '1正常 0禁用',
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='志愿者信息表';

CREATE TABLE IF NOT EXISTS `activity` (
                                          `id`             BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
                                          `title`          VARCHAR(128) NOT NULL COMMENT '活动标题',
    `content`        TEXT COMMENT '活动详情',
    `location`       VARCHAR(256) DEFAULT NULL COMMENT '活动地点',
    `signup_start`   DATETIME     DEFAULT NULL COMMENT '报名开始时间',
    `signup_end`     DATETIME     DEFAULT NULL COMMENT '报名结束时间',
    `start_time`     DATETIME     DEFAULT NULL COMMENT '活动开始时间',
    `end_time`       DATETIME     DEFAULT NULL COMMENT '活动结束时间',
    `max_volunteers` INT UNSIGNED NOT NULL DEFAULT 0 COMMENT '招募人数（unsigned 保证不为负）',
    `current_count`  INT UNSIGNED NOT NULL DEFAULT 0 COMMENT '已报名人数，与 registration 同事务维护',
    `status`         TINYINT      NOT NULL DEFAULT 0 COMMENT '0草稿 1报名中 2进行中 3已结束',
    `organizer_id`   BIGINT       DEFAULT NULL COMMENT '发布者ID',
    `create_time`    DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`    DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`        TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除 0否 1是',
    PRIMARY KEY (`id`),
    KEY `idx_status_start` (`status`, `start_time`),
    KEY `idx_organizer` (`organizer_id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='志愿活动表';

CREATE TABLE IF NOT EXISTS `registration` (
                                              `id`           BIGINT  NOT NULL AUTO_INCREMENT COMMENT '主键',
                                              `volunteer_id` BIGINT  NOT NULL COMMENT '志愿者ID',
                                              `activity_id`  BIGINT  NOT NULL COMMENT '活动ID',
                                              `status`       TINYINT DEFAULT 0 COMMENT '0待审核 1已通过 2已驳回',
                                              `apply_time`   DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '报名时间',
                                              `audit_time`   DATETIME DEFAULT NULL COMMENT '审核时间',
                                              PRIMARY KEY (`id`),
    -- 防重复报名的最终防线：应用层的 if 判断挡不住两个请求同时通过
    UNIQUE KEY `uk_volunteer_activity` (`volunteer_id`, `activity_id`),
    KEY `idx_activity` (`activity_id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='报名记录表';