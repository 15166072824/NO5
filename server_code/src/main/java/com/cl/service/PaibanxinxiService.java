package com.cl.service;

import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.service.IService;
import com.cl.utils.PageUtils;
import com.cl.entity.PaibanxinxiEntity;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;
import com.cl.entity.view.PaibanxinxiView;


/**
 * 排班信息
 *
 * @author 
 * @email 
 * @date 2025-03-27 15:44:15
 */
public interface PaibanxinxiService extends IService<PaibanxinxiEntity> {

    PageUtils queryPage(Map<String, Object> params);
    
   	List<PaibanxinxiView> selectListView(Wrapper<PaibanxinxiEntity> wrapper);
   	
   	PaibanxinxiView selectView(@Param("ew") Wrapper<PaibanxinxiEntity> wrapper);
   	
   	PageUtils queryPage(Map<String, Object> params,Wrapper<PaibanxinxiEntity> wrapper);
    
    /**
     * 检查医生在指定日期和时段是否已有排班
     * @param yishengzhanghao 医生账号
     * @param shangbanshijian 上班时间
     * @param shiduan 时段
     * @return 是否可以排班
     */
    boolean checkPaibanChongfu(String yishengzhanghao, java.util.Date shangbanshijian, String shiduan);

    /**
     * 保存排班信息（包含时段重复校验）
     * @param paibanxinxi 排班实体
     * @return 是否保存成功
     */
    boolean savePaiban(PaibanxinxiEntity paibanxinxi);

    /**
     * 更新排班信息（包含时段重复校验和预约订单处理）
     * @param paibanxinxi 排班实体
     * @return 是否更新成功
     */
    boolean updatePaiban(PaibanxinxiEntity paibanxinxi);

}

