package com.cl.service.impl;

import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.List;

import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.cl.utils.PageUtils;
import com.cl.utils.Query;


import com.cl.dao.YishengyuyueDao;
import com.cl.entity.YishengyuyueEntity;
import com.cl.service.YishengyuyueService;
import com.cl.service.NoticeService;
import com.cl.entity.view.YishengyuyueView;
import org.springframework.beans.factory.annotation.Autowired;

@Service("yishengyuyueService")
public class YishengyuyueServiceImpl extends ServiceImpl<YishengyuyueDao, YishengyuyueEntity> implements YishengyuyueService {
    
    @Autowired
    private NoticeService noticeService;

    	
    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        Page<YishengyuyueEntity> page = this.selectPage(
                new Query<YishengyuyueEntity>(params).getPage(),
                new EntityWrapper<YishengyuyueEntity>()
        );
        return new PageUtils(page);
    @Override
    public boolean checkYuyueRenxian(String yishengzhanghao, java.util.Date yuyueshijian) {
        java.sql.Timestamp timestamp = new java.sql.Timestamp(yuyueshijian.getTime());
        // 计算当前时段的开始和结束时间（假设每个时段为1小时）
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.setTime(yuyueshijian);
        cal.set(java.util.Calendar.MINUTE, 0);
        cal.set(java.util.Calendar.SECOND, 0);
        java.util.Date startTime = cal.getTime();
        
        cal.add(java.util.Calendar.HOUR, 1);
        java.util.Date endTime = cal.getTime();
        
        // 统计该医生在此时段的预约人数
        int count = this.selectCount(new EntityWrapper<YishengyuyueEntity>()
                .eq("yishengzhanghao", yishengzhanghao)
                .ge("yuyueshijian", startTime)
                .lt("yuyueshijian", endTime));
        
        return count < 5;
    }

    @Override
    public boolean saveYuyue(YishengyuyueEntity yishengyuyue) {
        // 首先校验人数限制
        if (!checkYuyueRenxian(yishengyuyue.getYishengzhanghao(), yishengyuyue.getYuyueshijian())) {
            return false;
        }
        // 设置预约编号
        yishengyuyue.setYuyuebianhao(String.valueOf(System.currentTimeMillis()));
        // 设置预约人数为1（因为每次预约代表一个人）
        yishengyuyue.setYuyuerenshu(1);
        // 设置默认审核状态为待审核
        if (yishengyuyue.getSfsh() == null) {
            yishengyuyue.setSfsh("待审核");
        }
        return this.insert(yishengyuyue);
    }

    @Override
    public boolean cancelYuyue(YishengyuyueEntity yishengyuyue, String reason) {
        if (yishengyuyue == null) {
            return false;
        }
        
        // 更新预约状态为已取消
        yishengyuyue.setSfsh("已取消");
        yishengyuyue.setShhf(reason);
        boolean result = this.updateById(yishengyuyue);
        
        // 发送通知
        if (result) {
            noticeService.sendNotice(yishengyuyue, reason);
        }
        
        return result;
    }
    
    @Override
	public PageUtils queryPage(Map<String, Object> params, Wrapper<YishengyuyueEntity> wrapper) {
		  Page<YishengyuyueView> page =new Query<YishengyuyueView>(params).getPage();
	        page.setRecords(baseMapper.selectListView(page,wrapper));
	    	PageUtils pageUtil = new PageUtils(page);
	    	return pageUtil;
 	}
    
	@Override
	public List<YishengyuyueView> selectListView(Wrapper<YishengyuyueEntity> wrapper) {
		return baseMapper.selectListView(wrapper);
	}

	@Override
	public YishengyuyueView selectView(Wrapper<YishengyuyueEntity> wrapper) {
		return baseMapper.selectView(wrapper);
	}
	
	

    @Override
    public List<Map<String, Object>> selectValue(Map<String, Object> params, Wrapper<YishengyuyueEntity> wrapper) {
        return baseMapper.selectValue(params, wrapper);
    }

    @Override
    public List<Map<String, Object>> selectTimeStatValue(Map<String, Object> params, Wrapper<YishengyuyueEntity> wrapper) {
        return baseMapper.selectTimeStatValue(params, wrapper);
    }

    @Override
    public List<Map<String, Object>> selectGroup(Map<String, Object> params, Wrapper<YishengyuyueEntity> wrapper) {
        return baseMapper.selectGroup(params, wrapper);
    }




}
