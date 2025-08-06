package com.haers.finance.controller.test;

import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.haers.finance.entity.*;
import com.haers.finance.service.*;
import com.haers.finance.utils.FinanceTaskUtils;
import com.haers.finance.utils.QwNoticeBodyUtils;
import com.haers.finance.utils.RedisUtils;
import com.haers.finance.utils.SnowFlakeUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.modelmapper.PropertyMap;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description 模块化定时任务
 * @Author Zjt
 * @Date 2024/12/16 14:43
 */
@Slf4j
@Api(tags = "财务定时模块-定时任务测试API")
@RestController
@RequestMapping("/Test/task")
public class FinanceModelTaskControoler {

    @Value("${qywx.AgentId}")
    private String AgentId;

    @Value("${qywx.Secret}")
    private String Secret;

    @Value("${qywx.CorpID}")
    private String CorpID;
    @Value("${qywx.urlNotice}")
    private String urlNotice;

    @Value("${key.redis.accessToken}")
    private String qWtoken;


    @Resource
    private RedisUtils redisUtils;
    @Resource
    private FinanceTaskLogService financeTaskLogService;
    @Resource
    private FinanceModelService financeModelService;
    @Resource
    private FinanceModelSonService financeModelSonService;
    @Resource
    private FinanceModelDetailService financeModelDetailService;
    @Resource
    private FinanceModelSonDetailService financeModelSonDetailService;


    /**
     * 定时自动创建模块和子任务
     *
     * @param params 项目ID
     */
    @ApiOperation(value = "定时自动创建模块和子任务", httpMethod = "POST")
    @RequestMapping(value = "/son_one", method = RequestMethod.POST)
    public void financeModelCreateTask(String params) {
        log.info("{}项目开始自动创建项目以及旗下子任务", params);
        FinanceModel financeModel = financeModelService.getOne(new QueryWrapper<FinanceModel>().eq("id", params));
        ModelMapper modelMapper = new ModelMapper();
        modelMapper.addMappings(new PropertyMap<FinanceModel, FinanceModelDetail>() {
            @Override
            protected void configure() {
                skip().setCreateTime(null);
                skip().setRedWarn(null);
                skip().setEarlyWarning(null);
                skip().setNodeTime(null);
            }
        });
        modelMapper.getConfiguration().setMatchingStrategy(MatchingStrategies.STRICT);
        FinanceModelDetail financeModelDetail = modelMapper.map(financeModel, FinanceModelDetail.class);
        financeModelDetail.setId(SnowFlakeUtil.getId());
        financeModelDetail.setFinanceModeId(financeModel.getId());
        financeModelDetail.setCreateTime(new Date());
        financeModelDetail.setActualType(0);
        financeModelDetail.setActualStatus(4);
        financeModelDetail.setSn(getModelSn());
        try {
            Map<String, String> mapDate = combinationTime(financeModel);
            SimpleDateFormat dateFormatter = new SimpleDateFormat("yyyy-MM-dd HH:mm");
            financeModelDetail.setRedWarn(dateFormatter.parse(mapDate.get("redWarn")));
            financeModelDetail.setEarlyWarning(dateFormatter.parse(mapDate.get("earlyWarning")));
            financeModelDetail.setNodeTime(dateFormatter.parse(mapDate.get("nodeTime")));
            financeModelDetail.setTimeNodeNum(timeFormatMill(mapDate.get("nodeTime")));
        } catch (Exception e) {
            e.printStackTrace();
            financeTaskLogService.save(new FinanceTaskLog(0, financeModelDetail.getSn() + "项目开始自动创建项目报错未创建",
                    "执行完成", null));
            log.error("定时任务创建FinanceModelDetail计算定时时间字段报错,项目ID：{}", params);
            return;
        }
        financeModelDetailService.save(financeModelDetail);
        log.info("{}项目开始自动创建项目完成", params);
        List<FinanceModelSon> financeModelSons = financeModelSonService.list(new QueryWrapper<FinanceModelSon>()
                .eq("model_id", financeModel.getId()));
        List<FinanceModelSonDetail> financeModelSonDetails = new ArrayList<>();
        for (FinanceModelSon financeModelSon : financeModelSons) {
            FinanceModelSonDetail financeModelSonDetail = modelMapper.map(financeModelSon, FinanceModelSonDetail.class);
            financeModelSonDetail.setId(SnowFlakeUtil.getId());
            financeModelSonDetail.setModelId(financeModelDetail.getId());
            financeModelSonDetail.setActualStatus(1);
            financeModelSonDetail.setActualType(0);
            financeModelSonDetail.setSn(financeModelDetail.getSn() + "-" + financeModelSon.getCode());
            financeModelSonDetails.add(financeModelSonDetail);
        }
        financeModelSonDetailService.saveBatch(financeModelSonDetails);
        log.info("{}项目开始自动创建子任务完成", params);
        log.info("{}项目开始自动创建项目以及旗下子任务全部完成，结束！", params);
        List<String> userCode = financeModelSons.stream().map(FinanceModelSon::getManagerCode).collect(Collectors.toList());
        String accessToken = getAccessToken();
        userCode.add(financeModel.getManagerCode());
        String body = QwNoticeBodyUtils.cereteModelDetail(userCode, AgentId, "www.baidu.com", financeModel.getModelName(),
                financeModel.getLevel(), financeModel.getTimeNode(), financeModelDetail.getSn());
        FinanceTaskUtils.getPushNotice(accessToken, body, null);
        financeTaskLogService.save(new FinanceTaskLog(0, financeModelDetail.getSn() + "项目开始自动创建项目完成",
                "执行完成", null));
        log.info("{}项目开始自动创建项目以及旗下子任务提醒各负责人完成", params);
    }

    /**
     * 计算各执行的日期
     *
     * @param financeModel 模块数据对象
     * @return 返回的时间
     */
    private Map<String, String> combinationTime(FinanceModel financeModel) throws Exception {
        Map<String, String> map = new HashMap<>();
        //每日频率
        if (2 == financeModel.getFrequencyType()) {
            map = countDay(financeModel);
        }
        //每月
        if (0 == financeModel.getFrequencyType()) {
            map = countMonth(financeModel);
        }
        //？每季和每月一样  暂定
        if (1 == financeModel.getFrequencyType()) {
            map = countMonth(financeModel);
        }
        return map;
    }

    /**
     * 按照每季度频率计算
     *
     * @param financeModel 模块数据
     * @return 日期时间
     */
    private Map<String, String> countQuarter(FinanceModel financeModel) {
        Map<String, String> map = new HashMap<>();
        boolean flag = false;
        if (0 == financeModel.getPushTimeMonth() || 0 == financeModel.getEarlyWarningMonth()) {
            flag = true;
        }


        return map;
    }

    /**
     * 按照每月频率计算
     *
     * @param financeModel 模块数据
     * @return 日期时间
     */
    private Map<String, String> countMonth(FinanceModel financeModel) throws ParseException {
        Map<String, String> map = new HashMap<>();
        boolean flag = false;
        if (0 == financeModel.getPushTimeMonth() || 0 == financeModel.getEarlyWarningMonth()) {
            flag = true;
        }
        String time = null;
        //earlyWarning
        if (0 == financeModel.getEarlyWarningMonth()) {
            time = DateUtil.format(new Date(), "yyyy-MM");
            map.put("earlyWarning", time + "-" + FinanceTaskUtils.formatDateString(financeModel.getEarlyWarning()) + ":00");
        } else {
            time = DateUtil.format(DateUtil.offsetMonth(new Date(), 1), "yyyy-MM");
            map.put("earlyWarning", time + "-" + FinanceTaskUtils.formatDateString(financeModel.getEarlyWarning()) + ":00");
        }
        //nodeTime
        String nodeTime = null;
        if (flag) {
            time = DateUtil.format(DateUtil.offsetMonth(new Date(), 1), "yyyy-MM");
            nodeTime = time + "-" + FinanceTaskUtils.formatDateString(financeModel.getTimeNode()) + ":00";
        } else {
            time = DateUtil.format(new Date(), "yyyy-MM");
            nodeTime = time + "-" + FinanceTaskUtils.formatDateString(financeModel.getTimeNode()) + ":00";
        }
        //redWarn
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date date = formatter.parse(nodeTime);
        String redTIme = DateUtil.format(DateUtil.offsetDay(date, 1), "yyyy-MM-dd") + " " + financeModel.getRedWarning();
        map.put("redWarn", redTIme);
        map.put("nodeTime", nodeTime);
        return map;
    }

    /**
     * 按照每日频率计算
     *
     * @param financeModel 模块数据
     * @return 日期时间
     */
    private Map<String, String> countDay(FinanceModel financeModel) throws ParseException {
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        Map<String, String> map = new HashMap<>();
        String time = DateUtil.format(DateUtil.offsetDay(new Date(), 0), "yyyy-MM-dd");
        map.put("earlyWarning", time + " " + financeModel.getEarlyWarning());
        map.put("nodeTime", time + " " + financeModel.getTimeNode());
        Date date = formatter.parse(time + " " + financeModel.getTimeNode());
        map.put("redWarn", String.valueOf(DateUtil.offsetMinute(date, 1)));
        return map;
    }


    /**
     * 自动生成项目编号
     *
     * @return
     */
    String getModelSn() {
        String time = DateUtil.format(new Date(), "yyyyMMdd");
        Integer num = 1;
        if (redisUtils.hasKey(time)) {
            num = Integer.valueOf(String.valueOf(redisUtils.get(time)));
            redisUtils.incr(time, 1);
        } else {
            redisUtils.set(time, 2, 86400);
        }
        return time + String.format("%05d", num);
    }


    /**
     * 定时检查预警期状态
     * type=0
     *
     * @param params 参数
     */
    @ApiOperation(value = "定时检查预警期状态", httpMethod = "POST")
    @RequestMapping(value = "/son_Two", method = RequestMethod.POST)
    public void inspectEarlyWarningTask(String params) {
        Long requestId = System.nanoTime();
        log.info("{}项目定时检查预警期状态开始,RequestID:{}", params, requestId);
        universalModelAndSon(requestId, params, 0);
        log.info("{}项目定时检查预警期状态结束！RequestID:{}", params, requestId);
        financeTaskLogService.save(new FinanceTaskLog(1, params + "项目开始自动检查预警状态",
                "执行完成", null));
    }

    /**
     * 红灯时间定时检查
     * 时间取节点日
     * type=1
     *
     * @param params 参数
     */
    @ApiOperation(value = "定时检查节点状态", httpMethod = "POST")
    @RequestMapping(value = "/son_Three", method = RequestMethod.POST)
    public void redLightWarningTask(String params) {
        Long requestId = System.nanoTime();
        log.info("{}项目定时检查节点日期状态开始,RequestID:{}", params, requestId);
        universalModelAndSon(requestId, params, 1);
        log.info("{}项目定时检查节点日期状态开始！RequestID:{}", params, requestId);
        financeTaskLogService.save(new FinanceTaskLog(3, params + "项目定时检查节点日期状态开始",
                "执行完成", null));
    }


    private void universalModelAndSon(Long requestId, String params, Integer type) {
        List<FinanceModelDetail> financeModelDetails = getFinanceModelDetails(params);
        if (null == financeModelDetails || 0 >= financeModelDetails.size()) {
            log.info("未找到{}该项目下符合要求的项目。RequestID:{}", params, requestId);
            return;
        }
        List<Long> ids = financeModelDetails.stream().map(FinanceModelDetail::getId).collect(Collectors.toList());
        List<FinanceModelSonDetail> financeModelSonDetails = getFinanceModelSonDetail(ids);
        if (null == financeModelSonDetails || 0 >= financeModelSonDetails.size()) {
            log.info("{}该项目下当前节点的所有子任务都已完成，结束！RequestID:{}", params, requestId);
            return;
        }
        //检查节点状态
        List<String> userCode = inspectModelDetailAndSon(financeModelDetails, financeModelSonDetails, type, requestId);
        if (null == userCode || 0 >= userCode.size()) {
            return;
        }
        log.info("需要提醒的code{}", userCode);
        String accessToken = getAccessToken();
        if (null == accessToken || 0 >= accessToken.length()) {
            log.error("获取Token失败，无法推送通知！,RequestID:{}", requestId);
            log.info("{}项目定时检查类型={}状态无法获取token。结束！RequestID:{}", params, type, requestId);
            return;
        }
        getPushNotice(accessToken, userCode, type, requestId,
                financeModelDetails.get(0).getModelName(),
                financeModelDetails.get(0).getLevel(),
                financeModelDetails.get(0).getTimeNode(),
                financeModelDetails.get(0).getSn()
        );
    }

    /**
     * @param accessToken 访问凭证
     * @param codeList    通知对象
     * @param type        通知类型 0预警 1节点红灯
     */
    private void getPushNotice(String accessToken, List<String> codeList, Integer type, Long requestId,
                               String modelName, Integer level, String timeNode, String modelSn) {
        String json = QwNoticeBodyUtils.warningDayAndRedBody(codeList, AgentId, urlNotice, type, modelName, level, timeNode, modelSn);
        FinanceTaskUtils.getPushNotice(accessToken, json, requestId);
    }

    private String getAccessToken() {
        String accessToken = null;
        if (redisUtils.hasKey(qWtoken)) {
            accessToken = (String) redisUtils.get(qWtoken);
        } else {
            accessToken = FinanceTaskUtils.getAccessToken(CorpID, Secret);
            redisUtils.set(qWtoken, accessToken, 7199);
        }
        return accessToken;
    }


    /**
     * 获取项目
     *
     * @param params 模块ID
     * @return
     */
    private List<FinanceModelDetail> getFinanceModelDetails(String params) {
        return financeModelDetailService.list(
                new QueryWrapper<FinanceModelDetail>()
                        .eq("id", params)
                        .ne("actual_status", 5)
                        .ne("actual_status", 0)
        );
    }

    /**
     * 获取指定项目下的子任务集合
     *
     * @param ids 项目id集合
     * @return
     */
    private List<FinanceModelSonDetail> getFinanceModelSonDetail(List<Long> ids) {
        return financeModelSonDetailService.list(
                new QueryWrapper<FinanceModelSonDetail>()
                        .in("model_id", ids)
        );
    }

    /**
     * 通用检查方法
     *
     * @param financeModelDetails    模块化数据集合
     * @param financeModelSonDetails 模块化子任务数据集合
     * @param type                   类型0预警日 1红灯日、接点日
     * @param requestId              RequestID
     * @return 用户code
     */
    private List<String> inspectModelDetailAndSon(List<FinanceModelDetail> financeModelDetails,
                                                  List<FinanceModelSonDetail> financeModelSonDetails,
                                                  Integer type,
                                                  Long requestId) {
        log.info("RequestID:{}。预警日/时间节点通用检查方法开始。参数:financeModelDetails={},financeModelSonDetails={},类型={},"
                , requestId, financeModelDetails, financeModelSonDetails, type);
        List<String> userCode = new ArrayList<>();
        for (FinanceModelDetail financeModelDetail : financeModelDetails) {
            //0已按期完成 1逾期已完成状态跳出本次进行下次循环
            if (1 == financeModelDetail.getActualStatus() || 0 == financeModelDetail.getActualStatus()) {
                log.info("RequestID:{}。项目:{}不符合检查状态，跳出检查。", requestId, financeModelDetail.getId());
                continue;
            }
            int i = 0;
            for (FinanceModelSonDetail financeModelSonDetail : financeModelSonDetails) {
                if (financeModelDetail.getId().equals(financeModelSonDetail.getModelId())) {
                    if (financeModelSonDetail.getActualStatus() != 0) {
                        i = 1;
                        if (0 == type) {
                            //预警日扫描 完成给绿灯，未完成给黄灯
                            financeModelSonDetail.setActualType(1);
                            financeModelSonDetail.setUpdateTime(new Date());
                            userCode.add(financeModelSonDetail.getManagerCode());
                        }
                        if (1 == type) {
                            //节点日扫描完成给绿灯，未完成给红灯
                            financeModelSonDetail.setActualType(2);
                            financeModelSonDetail.setUpdateTime(new Date());
                            userCode.add(financeModelSonDetail.getManagerCode());
                        }
                    }
                }
            }
            //预警日扫描 完成给绿灯 状态为按期完成，未完成给黄灯 状态不变
            if (0 == type) {
                if (i != 0) {
                    userCode.add(financeModelDetail.getManagerCode());
                    financeModelDetail.setActualType(1);
                } else {
                    financeModelDetail.setActualType(0);
                    financeModelDetail.setActualStatus(0);
                }
            }
            //节点日扫描 完成给绿灯 状态为按期完成，未完成给红灯 状态为2逾期未完成
            if (1 == type) {
                if (i != 0) {
                    userCode.add(financeModelDetail.getManagerCode());
                    financeModelDetail.setActualType(3);
                    financeModelDetail.setActualStatus(2);
                } else {
                    financeModelDetail.setActualType(0);
                    financeModelDetail.setActualStatus(0);
                }
            }
            financeModelDetail.setUpdateTime(new Date());
        }
        //批量更新状态
        financeModelDetailService.saveOrUpdateBatch(financeModelDetails);
        financeModelSonDetailService.saveOrUpdateBatch(financeModelSonDetails);
        log.info("RequestID:{}。预警日/时间节点通用检查方法结束。", requestId);
        return userCode;
    }


    /**
     * 字符串改为毫秒级时间戳
     *
     * @param time
     * @return
     */
    private Long timeFormatMill(String time) {
        String pattern = "yyyy-MM-dd HH:mm";
        SimpleDateFormat sdf = new SimpleDateFormat(pattern);
        long timestamp = 0;
        try {
            Date date = sdf.parse(time);
            timestamp = date.getTime();
            System.out.println("毫秒级时间戳: " + timestamp);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return timestamp;
    }
}
