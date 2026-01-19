package com.cl.service;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.cl.entity.JiuzhentongzhiEntity;
import com.cl.entity.PaibanxinxiEntity;
import com.cl.entity.YishengyuyueEntity;
import com.cl.service.impl.JiuzhentongzhiServiceImpl;
import com.cl.service.impl.PaibanxinxiServiceImpl;
import com.cl.service.impl.YishengyuyueServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@Service
public class AppointmentManageService {

    @Autowired
    private YishengyuyueServiceImpl yishengyuyueService;

    @Autowired
    private PaibanxinxiServiceImpl paibanxinxiService;

    @Autowired
    private JiuzhentongzhiServiceImpl jiuzhentongzhiService;

    private static final int DEFAULT_MAX_APPOINTMENTS = 10;

    public boolean checkAppointmentAvailability(Long paibanId) {
        PaibanxinxiEntity paiban = paibanxinxiService.selectById(paibanId);
        if (paiban == null) {
            return false;
        }
        if (!"正常".equals(paiban.getStatus())) {
            return false;
        }
        int maxAppointments = paiban.getHaoyuanshuliang() != null ? paiban.getHaoyuanshuliang() : DEFAULT_MAX_APPOINTMENTS;
        EntityWrapper<YishengyuyueEntity> wrapper = new EntityWrapper<>();
        wrapper.eq("paibanid", paibanId);
        wrapper.eq("yuyuezhuangtai", "正常");
        int currentCount = yishengyuyueService.selectCount(wrapper);
        return currentCount < maxAppointments;
    }

    public int getAvailableSlots(Long paibanId) {
        PaibanxinxiEntity paiban = paibanxinxiService.selectById(paibanId);
        if (paiban == null || !"正常".equals(paiban.getStatus())) {
            return 0;
        }
        int maxAppointments = paiban.getHaoyuanshuliang() != null ? paiban.getHaoyuanshuliang() : DEFAULT_MAX_APPOINTMENTS;
        EntityWrapper<YishengyuyueEntity> wrapper = new EntityWrapper<>();
        wrapper.eq("paibanid", paibanId);
        wrapper.eq("yuyuezhuangtai", "正常");
        int currentCount = yishengyuyueService.selectCount(wrapper);
        return Math.max(0, maxAppointments - currentCount);
    }

    @Transactional
    public boolean cancelAppointmentByPaibanChange(Long paibanId, String reason) {
        PaibanxinxiEntity paiban = paibanxinxiService.selectById(paibanId);
        if (paiban == null) {
            return false;
        }
        EntityWrapper<YishengyuyueEntity> wrapper = new EntityWrapper<>();
        wrapper.eq("paibanid", paibanId);
        wrapper.eq("yuyuezhuangtai", "正常");
        List<YishengyuyueEntity> appointments = yishengyuyueService.selectList(wrapper);
        for (YishengyuyueEntity appointment : appointments) {
            appointment.setYuyuezhuangtai("医生停诊");
            yishengyuyueService.updateById(appointment);
            JiuzhentongzhiEntity notification = new JiuzhentongzhiEntity();
            notification.setTongzhibianhao(generateNotificationNumber());
            notification.setYishengzhanghao(appointment.getYishengzhanghao());
            notification.setDianhua(appointment.getDianhua());
            notification.setJiuzhenshijian(appointment.getYuyueshijian());
            notification.setTongzhishijian(new Date());
            notification.setZhanghao(appointment.getZhanghao());
            notification.setShouji(appointment.getShouji());
            notification.setTongzhibeizhu(reason);
            jiuzhentongzhiService.insert(notification);
        }
        return true;
    }

    @Transactional
    public boolean updatePaibanStatus(Long paibanId, String status, String reason) {
        PaibanxinxiEntity paiban = paibanxinxiService.selectById(paibanId);
        if (paiban == null) {
            return false;
        }
        paiban.setStatus(status);
        paibanxinxiService.updateById(paiban);
        if ("停诊".equals(status) || "已取消".equals(status)) {
            cancelAppointmentByPaibanChange(paibanId, reason);
        }
        return true;
    }

    @Transactional
    public boolean updatePaibanTime(Long paibanId, Date newTime, String newStartTime, String newEndTime, String reason) {
        PaibanxinxiEntity paiban = paibanxinxiService.selectById(paibanId);
        if (paiban == null) {
            return false;
        }
        EntityWrapper<YishengyuyueEntity> wrapper = new EntityWrapper<>();
        wrapper.eq("paibanid", paibanId);
        wrapper.eq("yuyuezhuangtai", "正常");
        List<YishengyuyueEntity> appointments = yishengyuyueService.selectList(wrapper);
        
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String oldTimeStr = sdf.format(paiban.getShangbanshijian());
        String oldTimeRange = paiban.getShiduankaishi() + "-" + paiban.getShiduanjieshu();
        String newTimeStr = sdf.format(newTime);
        String newTimeRange = newStartTime + "-" + newEndTime;
        
        for (YishengyuyueEntity appointment : appointments) {
            try {
                Date oldAppointmentTime = appointment.getYuyueshijian();
                String oldAppointmentTimeStr = sdf.format(oldAppointmentTime);
                
                Date newAppointmentTime = calculateNewAppointmentTime(oldAppointmentTime, paiban.getShangbanshijian(), newTime);
                String newAppointmentTimeStr = sdf.format(newAppointmentTime);
                
                appointment.setYuyueshijian(newAppointmentTime);
                appointment.setYuyuezhuangtai("时间变更");
                yishengyuyueService.updateById(appointment);
                
                JiuzhentongzhiEntity notification = new JiuzhentongzhiEntity();
                notification.setTongzhibianhao(generateNotificationNumber());
                notification.setYishengzhanghao(appointment.getYishengzhanghao());
                notification.setDianhua(appointment.getDianhua());
                notification.setJiuzhenshijian(newAppointmentTime);
                notification.setTongzhishijian(new Date());
                notification.setZhanghao(appointment.getZhanghao());
                notification.setShouji(appointment.getShouji());
                notification.setTongzhibeizhu(reason + "。原预约时间：" + oldAppointmentTimeStr + "，新预约时间：" + newAppointmentTimeStr);
                jiuzhentongzhiService.insert(notification);
            } catch (Exception e) {
                throw new RuntimeException("更新预约失败，预约ID：" + appointment.getId() + "，错误：" + e.getMessage(), e);
            }
        }
        paiban.setShangbanshijian(newTime);
        paiban.setShiduankaishi(newStartTime);
        paiban.setShiduanjieshu(newEndTime);
        paibanxinxiService.updateById(paiban);
        return true;
    }

    private Date calculateNewAppointmentTime(Date oldAppointmentTime, Date oldPaibanTime, Date newPaibanTime) {
        if (oldPaibanTime == null || newPaibanTime == null) {
            return oldAppointmentTime;
        }
        long oldTimeMillis = oldAppointmentTime.getTime();
        long oldPaibanMillis = oldPaibanTime.getTime();
        long newPaibanMillis = newPaibanTime.getTime();
        
        long timeDiff = newPaibanMillis - oldPaibanMillis;
        return new Date(oldTimeMillis + timeDiff);
    }

    public boolean checkTimeSlotConflict(String doctorAccount, Date workTime, String startTime, String endTime, Long excludeId) {
        EntityWrapper<PaibanxinxiEntity> wrapper = new EntityWrapper<>();
        wrapper.eq("yishengzhanghao", doctorAccount);
        wrapper.eq("shangbanshijian", workTime);
        if (excludeId != null) {
            wrapper.ne("id", excludeId);
        }
        List<PaibanxinxiEntity> existingPaibans = paibanxinxiService.selectList(wrapper);
        for (PaibanxinxiEntity existing : existingPaibans) {
            if (isTimeOverlap(startTime, endTime, existing.getShiduankaishi(), existing.getShiduanjieshu())) {
                return true;
            }
        }
        return false;
    }

    private boolean isTimeOverlap(String start1, String end1, String start2, String end2) {
        if (start1 == null || end1 == null || start2 == null || end2 == null) {
            return false;
        }
        try {
            int s1 = Integer.parseInt(start1.replace(":", ""));
            int e1 = Integer.parseInt(end1.replace(":", ""));
            int s2 = Integer.parseInt(start2.replace(":", ""));
            int e2 = Integer.parseInt(end2.replace(":", ""));
            return !(e1 <= s2 || e2 <= s1);
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private String generateNotificationNumber() {
        return String.valueOf(System.currentTimeMillis());
    }
}
