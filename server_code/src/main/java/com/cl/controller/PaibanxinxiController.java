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
import com.cl.service.YishengyuyueService;
import com.cl.entity.YishengyuyueEntity;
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
 private YishengyuyueService yishengyuyueService;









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
@Transactional
@SysLog("新增排班信息")
public R save(@RequestBody PaibanxinxiEntity paibanxinxi, HttpServletRequest request){
 //ValidatorUtils.validateEntity(paibanxinxi);
 if(paibanxinxi.getShifangStartTime() != null && paibanxinxi.getShifangEndTime() != null) {
 if(paibanxinxi.getShifangStartTime().after(paibanxinxi.getShifangEndTime())) {
 return R.error("时段开始时间不能晚于结束时间");
 }
 EntityWrapper<PaibanxinxiEntity> ew = new EntityWrapper<PaibanxinxiEntity>();
 ew.eq("yishengzhanghao", paibanxinxi.getYishengzhanghao());
 ew.ne("id", paibanxinxi.getId() != null ? paibanxinxi.getId() : 0);
 ew.and(w -> w.between("shifang_start_time", paibanxinxi.getShifangStartTime(), paibanxinxi.getShifangEndTime())
 .or().between("shifang_end_time", paibanxinxi.getShifangStartTime(), paibanxinxi.getShifangEndTime())
 .or().and(w2 -> w2.le("shifang_start_time", paibanxinxi.getShifangStartTime())
 .ge("shifang_end_time", paibanxinxi.getShifangEndTime())));
 ew.eq("status", "normal");
 long count = paibanxinxiService.selectCount(ew);
 if(count > 0) {
 return R.error("该医生在该时段已有排班，时段冲突");
 }
 }
 if(paibanxinxi.getMaxYuyueCount() == null) {
 paibanxinxi.setMaxYuyueCount(20);
 }
 if(paibanxinxi.getCurrentYuyueCount() == null) {
 paibanxinxi.setCurrentYuyueCount(0);
 }
 if(paibanxinxi.getStatus() == null) {
 paibanxinxi.setStatus("normal");
 }
 paibanxinxiService.insert(paibanxinxi);
 return R.ok();
}
    
    /**
     * 前端保存
     */
    @Transactional
    @SysLog("新增排班信息")
    @RequestMapping("/add")
    public R add(@RequestBody PaibanxinxiEntity paibanxinxi, HttpServletRequest request){
     //ValidatorUtils.validateEntity(paibanxinxi);
        if(paibanxinxi.getShifangStartTime() != null && paibanxinxi.getShifangEndTime() != null) {
            if(paibanxinxi.getShifangStartTime().after(paibanxinxi.getShifangEndTime())) {
                return R.error("时段开始时间不能晚于结束时间");
            }
            EntityWrapper<PaibanxinxiEntity> ew = new EntityWrapper<PaibanxinxiEntity>();
            ew.eq("yishengzhanghao", paibanxinxi.getYishengzhanghao());
            ew.ne("id", paibanxinxi.getId() != null ? paibanxinxi.getId() : 0);
            ew.and(w -> w.between("shifang_start_time", paibanxinxi.getShifangStartTime(), paibanxinxi.getShifangEndTime())
                    .or().between("shifang_end_time", paibanxinxi.getShifangStartTime(), paibanxinxi.getShifangEndTime())
                    .or().and(w2 -> w2.le("shifang_start_time", paibanxinxi.getShifangStartTime())
                            .ge("shifang_end_time", paibanxinxi.getShifangEndTime())));
            ew.eq("status", "normal");
            long count = paibanxinxiService.selectCount(ew);
            if(count > 0) {
                return R.error("该医生在该时段已有排班，时段冲突");
            }
        }
        if(paibanxinxi.getMaxYuyueCount() == null) {
            paibanxinxi.setMaxYuyueCount(20);
        }
        if(paibanxinxi.getCurrentYuyueCount() == null) {
            paibanxinxi.setCurrentYuyueCount(0);
        }
        if(paibanxinxi.getStatus() == null) {
            paibanxinxi.setStatus("normal");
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
 //ValidatorUtils.validateEntity(paibanxinxi);
 PaibanxinxiEntity oldPaiban = paibanxinxiService.selectById(paibanxinxi.getId());
 if(oldPaiban != null) {
 String oldStatus = oldPaiban.getStatus();
 String newStatus = paibanxinxi.getStatus();
 if(oldStatus != null && !oldStatus.equals(newStatus) && "cancelled".equals(newStatus)) {
 EntityWrapper<YishengyuyueEntity> ew = new EntityWrapper<YishengyuyueEntity>();
 ew.eq("paiban_id", paibanxinxi.getId());
 ew.eq("sfsh", "待审核");
 List<YishengyuyueEntity> yuyueList = yishengyuyueService.selectList(ew);
 for(YishengyuyueEntity yuyue : yuyueList) {
 yuyue.setSfsh("已取消");
 yuyue.setShhf("该排班已停诊，预约自动取消");
 }
 if(yuyueList.size() > 0) {
 yishengyuyueService.updateBatchById(yuyueList);
 }
 }
 }
 if(paibanxinxi.getShifangStartTime() != null && paibanxinxi.getShifangEndTime() != null) {
 if(paibanxinxi.getShifangStartTime().after(paibanxinxi.getShifangEndTime())) {
 return R.error("时段开始时间不能晚于结束时间");
 }
 EntityWrapper<PaibanxinxiEntity> ew = new EntityWrapper<PaibanxinxiEntity>();
 ew.eq("yishengzhanghao", paibanxinxi.getYishengzhanghao());
 ew.ne("id", paibanxinxi.getId() != null ? paibanxinxi.getId() : 0);
 ew.and(w -> w.between("shifang_start_time", paibanxinxi.getShifangStartTime(), paibanxinxi.getShifangEndTime())
 .or().between("shifang_end_time", paibanxinxi.getShifangStartTime(), paibanxinxi.getShifangEndTime())
 .or().and(w2 -> w2.le("shifang_start_time", paibanxinxi.getShifangStartTime())
 .ge("shifang_end_time", paibanxinxi.getShifangEndTime())));
 ew.eq("status", "normal");
 long count = paibanxinxiService.selectCount(ew);
 if(count > 0) {
 return R.error("该医生在该时段已有排班，时段冲突");
 }
 }
 paibanxinxiService.updateById(paibanxinxi);
 return R.ok();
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
