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


import com.cl.dao.PaibanxinxiDao;
import com.cl.entity.PaibanxinxiEntity;
import com.cl.service.PaibanxinxiService;
import com.cl.entity.view.PaibanxinxiView;

@Service("paibanxinxiService")
public class PaibanxinxiServiceImpl extends ServiceImpl<PaibanxinxiDao, PaibanxinxiEntity> implements PaibanxinxiService {

    @Autowired
    private YishengyuyueService yishengyuyueService;
    
    @Autowired
    private NoticeService noticeService;

    	
    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        Page<PaibanxinxiEntity> page = this.selectPage(
                new Query<PaibanxinxiEntity>(params).getPage(),
                new EntityWrapper<PaibanxinxiEntity>()
        );
        return new PageUtils(page);
    }
    
    @Override
	public PageUtils queryPage(Map<String, Object> params, Wrapper<PaibanxinxiEntity> wrapper) {
		  Page<PaibanxinxiView> page =new Query<PaibanxinxiView>(params).getPage();
	        page.setRecords(baseMapper.selectListView(page,wrapper));
	    	PageUtils pageUtil = new PageUtils(page);
	    	return pageUtil;
 	}
    
	@Override
	public List<PaibanxinxiView> selectListView(Wrapper<PaibanxinxiEntity> wrapper) {
		return baseMapper.selectListView(wrapper);
	}

	@Override
	public PaibanxinxiView selectView(Wrapper<PaibanxinxiEntity> wrapper) {
		return baseMapper.selectView(wrapper);
	}

    @Override
    public boolean checkPaibanChongfu(String yishengzhanghao, java.util.Date shangbanshijian, String shiduan) {
        // 提取日期部分
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.setTime(shangbanshijian);
        cal.set(java.util.Calendar.HOUR_OF_DAY, 0);
        cal.set(java.util.Calendar.MINUTE, 0);
        cal.set(java.util.Calendar.SECOND, 0);
        java.util.Date startDate = cal.getTime();
        
        cal.add(java.util.Calendar.DAY_OF_MONTH, 1);
        java.util.Date endDate = cal.getTime();
        
        // 统计该医生在指定日期和时段的排班数
        int count = this.selectCount(new EntityWrapper<PaibanxinxiEntity>()
                .eq("yishengzhanghao", yishengzhanghao)
                .eq("shiduan", shiduan)
                .ge("shangbanshijian", startDate)
                .lt("shangbanshijian", endDate));
        
        return count == 0;
    }

    @Override
    public boolean savePaiban(PaibanxinxiEntity paibanxinxi) {
        // 首先校验时段重复
        if (!checkPaibanChongfu(paibanxinxi.getYishengzhanghao(), paibanxinxi.getShangbanshijian(), paibanxinxi.getShiduan())) {
            return false;
        }
        // 设置发布时间为当前时间
        if (paibanxinxi.getFabushijian() == null) {
            paibanxinxi.setFabushijian(new java.util.Date());
        }
        return this.insert(paibanxinxi);
    }

    @Override
    public boolean updatePaiban(PaibanxinxiEntity paibanxinxi) {
        // 获取原排班信息
        PaibanxinxiEntity oldPaiban = this.selectById(paibanxinxi.getId());
        if (oldPaiban == null) {
            return false;
        }
        
        // 检查时段是否重复（排除当前排班）
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.setTime(paibanxinxi.getShangbanshijian());
        cal.set(java.util.Calendar.HOUR_OF_DAY, 0);
        cal.set(java.util.Calendar.MINUTE, 0);
        cal.set(java.util.Calendar.SECOND, 0);
        java.util.Date startDate = cal.getTime();
        
        cal.add(java.util.Calendar.DAY_OF_MONTH, 1);
        java.util.Date endDate = cal.getTime();
        
        int count = this.selectCount(new EntityWrapper<PaibanxinxiEntity>()
                .eq("yishengzhanghao", paibanxinxi.getYishengzhanghao())
                .eq("shiduan", paibanxinxi.getShiduan())
                .ge("shangbanshijian", startDate)
                .lt("shangbanshijian", endDate)
                .ne("id", paibanxinxi.getId()));
        
        if (count > 0) {
            return false;
        }
        
        // 如果是停诊或时间修改，处理相关预约订单
        if (("停诊".equals(paibanxinxi.getBanci()) || !oldPaiban.getShangbanshijian().equals(paibanxinxi.getShangbanshijian()))) {
            // 查找该医生在该时段的预约订单
            List<YishengyuyueEntity> yuyueList = yishengyuyueService.selectList(new EntityWrapper<YishengyuyueEntity>()
                    .eq("yishengzhanghao", paibanxinxi.getYishengzhanghao())
                    .eq("yuyueshijian", oldPaiban.getShangbanshijian())
                    .eq("sfsh", "待审核"));
            
            // 调用通知服务发送通知
            for (YishengyuyueEntity yuyue : yuyueList) {
                yuyue.setSfsh("已取消");
                yuyue.setShhf("医生停诊或出诊时间修改，预约已取消");
                yishengyuyueService.updateById(yuyue);
                
                // 发送通知
                noticeService.sendNotice(yuyue, "您预约的医生停诊或出诊时间修改，预约已取消，请重新预约");
            }
        }
        
        return this.updateById(paibanxinxi);
    }
}
