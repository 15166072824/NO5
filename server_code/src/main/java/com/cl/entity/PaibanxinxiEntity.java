package com.cl.entity;

import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.lang.reflect.InvocationTargetException;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.beanutils.BeanUtils;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.enums.FieldFill;
import com.baomidou.mybatisplus.enums.IdType;


/**
 * 排班信息
 * 数据库通用操作实体类（普通增删改查）
 * @author 
 * @email 
 * @date 2025-03-27 15:44:15
 */
@TableName("paibanxinxi")
public class PaibanxinxiEntity<T> implements Serializable {
	private static final long serialVersionUID = 1L;


	public PaibanxinxiEntity() {
		
	}
	
	public PaibanxinxiEntity(T t) {
		try {
			BeanUtils.copyProperties(this, t);
		} catch (IllegalAccessException | InvocationTargetException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
	
	/**
	 * 主键id
	 */
	@TableId(type = IdType.AUTO)
	private Long id;
	/**
	 * 医生账号
	 */
					
	private String yishengzhanghao;
	
	/**
	 * 医生姓名
	 */
					
	private String yishengxingming;
	
	/**
	 * 班次
	 */
					
	private String banci;
	
	/**
	 * 上班时间
	 */
				
	@JsonFormat(locale="zh", timezone="GMT+8", pattern="yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat 		
	private Date shangbanshijian;
	
	/**
	 * 上班时长\小时
	 */
					
	private Integer shangbanshizhang;
	
	/**
	 * 休假时间
	 */
				
	@JsonFormat(locale="zh", timezone="GMT+8", pattern="yyyy-MM-dd")
	@DateTimeFormat 		
	private Date xiujiashijian;
	
	/**
	 * 发布时间
	 */
				
	@JsonFormat(locale="zh", timezone="GMT+8", pattern="yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat 		
	private Date fabushijian;
	
	/**
	 * 备注
	 */
						
	private String beizhu;
	
	/**
	 * 最大预约人数
	 */
						
	private Integer maxYuyueCount;
	
	/**
	 * 当前预约人数
	 */
						
	private Integer currentYuyueCount;
	
	/**
	 * 时段开始时间
	 */
					
	@JsonFormat(locale="zh", timezone="GMT+8", pattern="yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat  		
	private Date shifangStartTime;
	
	/**
	 * 时段结束时间
	 */
					
	@JsonFormat(locale="zh", timezone="GMT+8", pattern="yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat  		
	private Date shifangEndTime;
	
	/**
	 * 状态：normal-正常，cancelled-停诊
	 */
						
	private String status;


	@JsonFormat(locale="zh", timezone="GMT+8", pattern="yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat
	private Date addtime;

	public Date getAddtime() {
		return addtime;
	}
	public void setAddtime(Date addtime) {
		this.addtime = addtime;
	}
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}
	/**
	 * 设置：医生账号
	 */
	public void setYishengzhanghao(String yishengzhanghao) {
		this.yishengzhanghao = yishengzhanghao;
	}
	/**
	 * 获取：医生账号
	 */
	public String getYishengzhanghao() {
		return yishengzhanghao;
	}
	/**
	 * 设置：医生姓名
	 */
	public void setYishengxingming(String yishengxingming) {
		this.yishengxingming = yishengxingming;
	}
	/**
	 * 获取：医生姓名
	 */
	public String getYishengxingming() {
		return yishengxingming;
	}
	/**
	 * 设置：班次
	 */
	public void setBanci(String banci) {
		this.banci = banci;
	}
	/**
	 * 获取：班次
	 */
	public String getBanci() {
		return banci;
	}
	/**
	 * 设置：上班时间
	 */
	public void setShangbanshijian(Date shangbanshijian) {
		this.shangbanshijian = shangbanshijian;
	}
	/**
	 * 获取：上班时间
	 */
	public Date getShangbanshijian() {
		return shangbanshijian;
	}
	/**
	 * 设置：上班时长\小时
	 */
	public void setShangbanshizhang(Integer shangbanshizhang) {
		this.shangbanshizhang = shangbanshizhang;
	}
	/**
	 * 获取：上班时长\小时
	 */
	public Integer getShangbanshizhang() {
		return shangbanshizhang;
	}
	/**
	 * 设置：休假时间
	 */
	public void setXiujiashijian(Date xiujiashijian) {
		this.xiujiashijian = xiujiashijian;
	}
	/**
	 * 获取：休假时间
	 */
	public Date getXiujiashijian() {
		return xiujiashijian;
	}
	/**
	 * 设置：发布时间
	 */
	public void setFabushijian(Date fabushijian) {
		this.fabushijian = fabushijian;
	}
	/**
	 * 获取：发布时间
	 */
	public Date getFabushijian() {
		return fabushijian;
	}
	/**
	 * 设置：备注
	 */
	public void setBeizhu(String beizhu) {
		this.beizhu = beizhu;
	}
	/**
	 * 获取：备注
	 */
	public String getBeizhu() {
		return beizhu;
	}
	/**
	 * 设置：最大预约人数
	 */
	public void setMaxYuyueCount(Integer maxYuyueCount) {
		this.maxYuyueCount = maxYuyueCount;
	}
	/**
	 * 获取：最大预约人数
	 */
	public Integer getMaxYuyueCount() {
		return maxYuyueCount;
	}
	/**
	 * 设置：当前预约人数
	 */
	public void setCurrentYuyueCount(Integer currentYuyueCount) {
		this.currentYuyueCount = currentYuyueCount;
	}
	/**
	 * 获取：当前预约人数
	 */
	public Integer getCurrentYuyueCount() {
		return currentYuyueCount;
	}
	/**
	 * 设置：时段开始时间
	 */
	public void setShifangStartTime(Date shifangStartTime) {
		this.shifangStartTime = shifangStartTime;
	}
	/**
	 * 获取：时段开始时间
	 */
	public Date getShifangStartTime() {
		return shifangStartTime;
	}
	/**
	 * 设置：时段结束时间
	 */
	public void setShifangEndTime(Date shifangEndTime) {
		this.shifangEndTime = shifangEndTime;
	}
	/**
	 * 获取：时段结束时间
	 */
	public Date getShifangEndTime() {
		return shifangEndTime;
	}
	/**
	 * 设置：状态
	 */
	public void setStatus(String status) {
		this.status = status;
	}
	/**
	 * 获取：状态
	 */
	public String getStatus() {
		return status;
	}

}
