-- 为排班信息表添加号源相关字段
ALTER TABLE `paibanxinxi` 
ADD COLUMN `max_yuyue_count` INT(11) NOT NULL DEFAULT '20' COMMENT '最大预约人数' AFTER `beizhu`,
ADD COLUMN `current_yuyue_count` INT(11) NOT NULL DEFAULT '0' COMMENT '当前预约人数' AFTER `max_yuyue_count`,
ADD COLUMN `shifang_start_time` DATETIME NULL COMMENT '时段开始时间' AFTER `current_yuyue_count`,
ADD COLUMN `shifang_end_time` DATETIME NULL COMMENT '时段结束时间' AFTER `shifang_start_time`,
ADD COLUMN `status` VARCHAR(20) NOT NULL DEFAULT 'normal' COMMENT '状态：normal-正常，cancelled-停诊' AFTER `shifang_end_time`;

-- 为医生预约表添加时段关联字段
ALTER TABLE `yishengyuyue` 
ADD COLUMN `paiban_id` BIGINT(20) NULL COMMENT '排班ID' AFTER `id`,
ADD COLUMN `shifang_start_time` DATETIME NULL COMMENT '时段开始时间' AFTER `paiban_id`,
ADD COLUMN `shifang_end_time` DATETIME NULL COMMENT '时段结束时间' AFTER `shifang_start_time`;

-- 创建索引以提高查询效率
CREATE INDEX `idx_paiban_yisheng_time` ON `paibanxinxi`(`yishengzhanghao`, `shifang_start_time`, `shifang_end_time`);
CREATE INDEX `idx_yuyue_paiban` ON `yishengyuyue`(`paiban_id`);
CREATE INDEX `idx_yuyue_time` ON `yishengyuyue`(`yuyueshijian`);
