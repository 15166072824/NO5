package com.cl.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

import com.cl.service.NoticeService;
import com.cl.service.MessagesService;
import com.cl.entity.MessagesEntity;
import com.cl.entity.YishengyuyueEntity;

/**
 * 通知服务实现类
 * 用于发送医生停诊或出诊时间修改的通知
 */
@Service("noticeService")
public class NoticeServiceImpl implements NoticeService {

    @Autowired
    private MessagesService messagesService;

    @Override
    public void sendNotice(YishengyuyueEntity yuyue, String message) {
        // 创建消息实体
        MessagesEntity msg = new MessagesEntity();
        msg.setAddtime(new java.util.Date());
        msg.setContent(message);
        msg.setUsername("system");
        
        // 设置接收用户ID（患者ID）
        if (yuyue != null && yuyue.getHuanzheid() != null) {
            msg.setUserid(yuyue.getHuanzheid());
        }
        
        // 保存消息
        messagesService.insert(msg);
    }

    @Override
    public void batchSendNotice(java.util.List<YishengyuyueEntity> yuyueList, String message) {
        if (yuyueList == null || yuyueList.isEmpty()) {
            return;
        }
        
        for (YishengyuyueEntity yuyue : yuyueList) {
            sendNotice(yuyue, message);
        }
    }

}
