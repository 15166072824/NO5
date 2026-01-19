package com.cl.controller;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.text.ParseException;
import java.util.*;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;

import com.cl.utils.ValidatorUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.cl.annotation.IgnoreAuth;
import com.cl.annotation.SysLog;

import com.cl.entity.PaibanxinxiEntity;
import com.cl.entity.view.PaibanxinxiView;

import com.cl.service.PaibanxinxiService;
import com.cl.service.TokenService;
import com.cl.utils.PageUtils;
import com.cl.utils.R;
import com.cl.utils.MPUtil;
import com.cl.utils.MapUtils;
import com.cl.utils.CommonUtil;

/**
 * 排班信息
 * 后端接口
 * @author 
 * @email 
 * @date 2025-03-27 15:44:15
 */
@RestController
@RequestMapping("/paibanxinxi")
public class PaibanxinxiController {
    @Autowired
    private PaibanxinxiService paibanxinxiService;

    @Autowired
    private AppointmentManageService appointmentManageService;









    /**
     * 后台列表
     */
    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params,PaibanxinxiEntity paibanxinxi,
                                                                                                                                                    HttpServletRequest request){
                    String tableName = request.getSession().getAttribute("tableName").toString();
                                            if(tableName.equals("yisheng")) {
                    paibanxinxi.setYishengzhanghao((String)request.getSession().getAttribute("username"));
                                    }
                                                                                                                                                                                                                                                                    EntityWrapper<PaibanxinxiEntity> ew = new EntityWrapper<PaibanxinxiEntity>();
                                                                                                                                                                                                                                
        
        
        PageUtils page = paibanxinxiService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, paibanxinxi), params), params));
        return R.ok().put("data", page);
    }







    /**
     * 前端列表
     */
	@IgnoreAuth
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params,PaibanxinxiEntity paibanxinxi,
		HttpServletRequest request){
        EntityWrapper<PaibanxinxiEntity> ew = new EntityWrapper<PaibanxinxiEntity>();

		PageUtils page = paibanxinxiService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, paibanxinxi), params), params));
        return R.ok().put("data", page);
    }

	/**
     * 列表
     */
    @RequestMapping("/lists")
    public R list( PaibanxinxiEntity paibanxinxi){
       	EntityWrapper<PaibanxinxiEntity> ew = new EntityWrapper<PaibanxinxiEntity>();
      	ew.allEq(MPUtil.allEQMapPre( paibanxinxi, "paibanxinxi")); 
        return R.ok().put("data", paibanxinxiService.selectListView(ew));
    }

	 /**
     * 查询
     */
    @RequestMapping("/query")
    public R query(PaibanxinxiEntity paibanxinxi){
        EntityWrapper< PaibanxinxiEntity> ew = new EntityWrapper< PaibanxinxiEntity>();
 		ew.allEq(MPUtil.allEQMapPre( paibanxinxi, "paibanxinxi")); 
		PaibanxinxiView paibanxinxiView =  paibanxinxiService.selectView(ew);
		return R.ok("查询排班信息成功").put("data", paibanxinxiView);
    }
	
    /**
     * 后端详情
     */
    @RequestMapping("/info/{id}")
    public R info(@PathVariable("id") Long id){
        PaibanxinxiEntity paibanxinxi = paibanxinxiService.selectById(id);
		paibanxinxi = paibanxinxiService.selectView(new EntityWrapper<PaibanxinxiEntity>().eq("id", id));
        return R.ok().put("data", paibanxinxi);
    }

    /**
     * 前端详情
     */
	@IgnoreAuth
    @RequestMapping("/detail/{id}")
    public R detail(@PathVariable("id") Long id){
        PaibanxinxiEntity paibanxinxi = paibanxinxiService.selectById(id);
		paibanxinxi = paibanxinxiService.selectView(new EntityWrapper<PaibanxinxiEntity>().eq("id", id));
        return R.ok().put("data", paibanxinxi);
    }
    



    /**
     * 后端保存
     */
    @RequestMapping("/save")
    @SysLog("新增排班信息")
    public R save(@RequestBody PaibanxinxiEntity paibanxinxi, HttpServletRequest request){
    	//ValidatorUtils.validateEntity(paibanxinxi);
        paibanxinxiService.insert(paibanxinxi);
        return R.ok();
    }
    
    /**
     * 前端保存
     */
    @SysLog("新增排班信息")
    @RequestMapping("/add")
    public R add(@RequestBody PaibanxinxiEntity paibanxinxi, HttpServletRequest request){
    	//ValidatorUtils.validateEntity(paibanxinxi);
        if (appointmentManageService.checkTimeSlotConflict(paibanxinxi.getYishengzhanghao(), paibanxinxi.getShangbanshijian(), paibanxinxi.getShiduankaishi(), paibanxinxi.getShiduanjieshu(), null)) {
            return R.error("该医生在此时间段已有排班，请选择其他时间段");
        }
        if (paibanxinxi.getHaoyuanshuliang() == null || paibanxinxi.getHaoyuanshuliang() <= 0) {
            paibanxinxi.setHaoyuanshuliang(10);
        }
        if (paibanxinxi.getStatus() == null) {
            paibanxinxi.setStatus("正常");
        }
        paibanxinxiService.insert(paibanxinxi);
        return R.ok();
    }



    /**
     * 修改
     */
    @RequestMapping("/update")
    @Transactional
    @SysLog("修改排班信息")
    public R update(@RequestBody PaibanxinxiEntity paibanxinxi, HttpServletRequest request){
        PaibanxinxiEntity oldPaiban = paibanxinxiService.selectById(paibanxinxi.getId());
        if (oldPaiban == null) {
            return R.error("排班信息不存在");
        }
        if (appointmentManageService.checkTimeSlotConflict(paibanxinxi.getYishengzhanghao(), paibanxinxi.getShangbanshijian(), paibanxinxi.getShiduankaishi(), paibanxinxi.getShiduanjieshu(), paibanxinxi.getId())) {
            return R.error("该医生在此时间段已有排班，请选择其他时间段");
        }
        if ("停诊".equals(paibanxinxi.getStatus()) && !"停诊".equals(oldPaiban.getStatus())) {
            appointmentManageService.updatePaibanStatus(paibanxinxi.getId(), "停诊", "医生停诊通知");
        }
        if ("已取消".equals(paibanxinxi.getStatus()) && !"已取消".equals(oldPaiban.getStatus())) {
            appointmentManageService.updatePaibanStatus(paibanxinxi.getId(), "已取消", "排班已取消通知");
        }
        boolean timeChanged = isTimeChanged(paibanxinxi, oldPaiban);
        if (timeChanged) {
            String reason = "医生出诊时间已调整";
            try {
                appointmentManageService.updatePaibanTime(paibanxinxi.getId(), paibanxinxi.getShangbanshijian(), paibanxinxi.getShiduankaishi(), paibanxinxi.getShiduanjieshu(), reason);
            } catch (Exception e) {
                return R.error("更新预约失败：" + e.getMessage());
            }
        }
        paibanxinxiService.updateById(paibanxinxi);
        return R.ok();
    }

    private boolean isTimeChanged(PaibanxinxiEntity newPaiban, PaibanxinxiEntity oldPaiban) {
        Date newShangbanshijian = newPaiban.getShangbanshijian();
        Date oldShangbanshijian = oldPaiban.getShangbanshijian();
        String newShiduankaishi = newPaiban.getShiduankaishi();
        String oldShiduankaishi = oldPaiban.getShiduankaishi();
        String newShiduanjieshu = newPaiban.getShiduanjieshu();
        String oldShiduanjieshu = oldPaiban.getShiduanjieshu();
        
        boolean shangbanshijianChanged = (newShangbanshijian == null && oldShangbanshijian != null) ||
                (newShangbanshijian != null && oldShangbanshijian == null) ||
                (newShangbanshijian != null && oldShangbanshijian != null && !newShangbanshijian.equals(oldShangbanshijian));
        
        boolean shiduankaishiChanged = (newShiduankaishi == null && oldShiduankaishi != null) ||
                (newShiduankaishi != null && oldShiduankaishi == null) ||
                (newShiduankaishi != null && oldShiduankaishi != null && !newShiduankaishi.equals(oldShiduankaishi));
        
        boolean shiduanjieshuChanged = (newShiduanjieshu == null && oldShiduanjieshu != null) ||
                (newShiduanjieshu != null && oldShiduanjieshu == null) ||
                (newShiduanjieshu != null && oldShiduanjieshu != null && !newShiduanjieshu.equals(oldShiduanjieshu));
        
        return shangbanshijianChanged || shiduankaishiChanged || shiduanjieshuChanged;
    }



    

    /**
     * 删除
     */
    @RequestMapping("/delete")
    @SysLog("删除排班信息")
    public R delete(@RequestBody Long[] ids){
        paibanxinxiService.deleteBatchIds(Arrays.asList(ids));
        return R.ok();
    }
    
	









}
