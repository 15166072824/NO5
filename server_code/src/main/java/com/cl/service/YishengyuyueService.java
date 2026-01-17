package com.cl.service;

import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.service.IService;
import com.cl.utils.PageUtils;
import com.cl.entity.YishengyuyueEntity;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;
import com.cl.entity.view.YishengyuyueView;


/**
 * 医生预约
 *
 * @author 
 * @email 
 * @date 2025-03-27 15:44:15
 */
public interface YishengyuyueService extends IService<YishengyuyueEntity> {

    PageUtils queryPage(Map<String, Object> params);
    
   	List<YishengyuyueView> selectListView(Wrapper<YishengyuyueEntity> wrapper);
   	
   	YishengyuyueView selectView(@Param("ew") Wrapper<YishengyuyueEntity> wrapper);
   	
   	PageUtils queryPage(Map<String, Object> params,Wrapper<YishengyuyueEntity> wrapper);
   	
   
    List<Map<String, Object>> selectValue(Map<String, Object> params,Wrapper<YishengyuyueEntity> wrapper);

    List<Map<String, Object>> selectTimeStatValue(Map<String, Object> params,Wrapper<YishengyuyueEntity> wrapper);

    List<Map<String, Object>> selectGroup(Map<String, Object> params,Wrapper<YishengyuyueEntity> wrapper);

    /**
     * 检查医生在指定时段的预约人数是否超过限制
     * @param yishengzhanghao 医生账号
     * @param yuyueshijian 预约时间
     * @return 是否可以预约
     */
    boolean checkYuyueRenxian(String yishengzhanghao, java.util.Date yuyueshijian);

    /**
     * 保存预约信息（包含人数限制校验）
     * @param yishengyuyue 预约实体
     * @return 是否保存成功
     */
    boolean saveYuyue(YishengyuyueEntity yishengyuyue);
    
    /**
     * 取消预约并发送通知
     * @param yishengyuyue 预约实体
     * @param reason 取消原因
     * @return 是否取消成功
     */
    boolean cancelYuyue(YishengyuyueEntity yishengyuyue, String reason);

}

