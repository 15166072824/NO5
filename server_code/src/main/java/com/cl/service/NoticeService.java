package com.cl.service;

import com.cl.entity.YishengyuyueEntity;

/**
 * 通知服务接口
 * 用于发送医生停诊或出诊时间修改的通知
 */
public interface NoticeService {

    /**
     * 发送医生停诊或出诊时间修改的通知
     * @param yuyue 预约订单
     * @param message 通知消息
     */
    void sendNotice(YishengyuyueEntity yuyue, String message);
    
    /**
     * 批量发送通知
     * @param yuyueList 预约订单列表
     * @param message 通知消息
     */
    void batchSendNotice(java.util.List<YishengyuyueEntity> yuyueList, String message);

}
