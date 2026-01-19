-- 修改排班信息表，添加号源管理相关字段
ALTER TABLE `paibanxinxi` 
ADD COLUMN `haoyuanshuliang` INT(11) NOT NULL DEFAULT 10 COMMENT '号源数量（该时段最大预约人数）' AFTER `shangbanshizhang`,
ADD COLUMN `shiduankaishi` VARCHAR(50) NULL COMMENT '时段起始时间（如：08:00）' AFTER `haoyuanshuliang`,
ADD COLUMN `shiduanjieshu` VARCHAR(50) NULL COMMENT '时段结束时间（如：09:00）' AFTER `shiduankaishi`,
ADD COLUMN `status` VARCHAR(20) NOT NULL DEFAULT '正常' COMMENT '排班状态（正常、停诊、已取消）' AFTER `shiduanjieshu`;

-- 修改医生预约表，添加预约状态字段
ALTER TABLE `yishengyuyue` 
ADD COLUMN `yuyuezhuangtai` VARCHAR(20) NOT NULL DEFAULT '正常' COMMENT '预约状态（正常、已取消、医生停诊）' AFTER `shhf`,
ADD COLUMN `paibanid` BIGINT(20) NULL COMMENT '关联的排班ID' AFTER `yuyuezhuangtai`;

-- 添加唯一索引，防止同一医生同一时段出现重复排班
ALTER TABLE `paibanxinxi` 
ADD UNIQUE INDEX `unique_doctor_time_slot` (`yishengzhanghao`, `shangbanshijian`, `shiduankaishi`, `shiduanjieshu`) COMMENT '同一医生同一时段唯一索引';
