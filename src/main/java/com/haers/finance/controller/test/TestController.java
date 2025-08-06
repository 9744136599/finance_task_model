package com.haers.finance.controller.test;

import cn.hutool.core.date.DateUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.haers.finance.config.task.CronTaskRegistrar;
import com.haers.finance.config.task.SchedulingRunnable;
import com.haers.finance.constant.FinacneTaskConstant;
import com.haers.finance.entity.*;
import com.haers.finance.enums.Result;
import com.haers.finance.enums.ReturnCode;
import com.haers.finance.mapper.FinanceModelMapper;
import com.haers.finance.service.*;
import com.haers.finance.utils.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.modelmapper.PropertyMap;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description 定时任务测试
 * @Author Zjt
 * @Date 2025/1/6 12:39
 */
@Api(tags = "财务定时模块-定时任务测试API")
@Slf4j
@RestController
@RequestMapping("/Test/task")
public class TestController {
    @Resource
    private BaseService baseService;
    @Resource
    private FinanceTaskLogService financeTaskLogService;
    @Autowired
    private CronTaskRegistrar cronTaskRegistrar;
    @Resource
    private FinanceModelMapper financeModelMapper;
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
    private FinanceModelService financeModelService;
    @Resource
    private FinanceModelSonService financeModelSonService;
    @Resource
    private FinanceModelDetailService financeModelDetailService;
    @Resource
    private FinanceModelSonDetailService financeModelSonDetailService;

//    @ApiOperation(value = "定时扫描生成次日推送定时", httpMethod = "GET")
//    @RequestMapping(value = "/projectTask", method = RequestMethod.GET)
//    public Result<?> projectTask() {
//        log.info("定时扫描生成次日推送定时:开始");
//        //获取次日几号
//        LocalDate today = LocalDate.now();
//        String dd = FinanceDateUtils.getNextDay(new Date());
//        String month = getMonthNum(today);
//        Integer num = getQuarter(today);
//        Integer numSub = 0;
//        if (num == 3) {
//            numSub = 1;
//        } else {
//            numSub = num - 1;
//        }
//        List<FinanceModel> financeModels = financeModelMapper.listMonehAndDay(String.valueOf(Integer.parseInt(dd)), month, num, numSub);
//        if (null == financeModels || 0 >= financeModels.size()) {
//            financeTaskLogService.save(new FinanceTaskLog(4, "定时扫描生成次日推送定时未找到需要推送的数据", "执行完成", null));
//            log.info("定时扫描生成次日推送定时:未找到需要推送的数据。结束");
//            return Result.failed(ReturnCode.PARA_NULL);
//        }
//
//        List<Map<String, Object>> body = new ArrayList<>();
//        //生成待执行的定时任务
//        for (FinanceModel financeModel : financeModels) {
//            String cron = FinanceTaskUtils.getCron(financeModel.getFrequencyType(), financeModel.getPushTime());
//            SchedulingRunnable task = new SchedulingRunnable(
//                    FinacneTaskConstant.FINANCE_TASK,
//                    FinacneTaskConstant.CREATE_MODEL_TIME,
//                    String.valueOf(financeModel.getId())
//            );
//            cronTaskRegistrar.addCronTask(task, cron);
//            Map<String, Object> map = new HashMap<>();
//            map.put("body", financeModel.getId());
//            map.put("crom", cron);
//            body.add(map);
//        }
//        financeTaskLogService.save(new FinanceTaskLog(
//                4,
//                "定时扫描生成次日推送定时共生成" + financeModels.size() + "条定时",
//                "正常结束", JSONUtil.toJsonStr(body)
//        ));
//        log.info("定时扫描生成次日推送定时:结束");
//        return Result.succeed("完成");
//    }
//
//    /**
//     * 获取当前月份是第几天
//     *
//     * @return 当前季度第几个月
//     */
//    private Integer getQuarter(LocalDate today) {
//        int monthNumber = today.getMonthValue();
//        Set<Integer> monthOne = new HashSet<>();
//        monthOne.add(1);
//        monthOne.add(4);
//        monthOne.add(7);
//        monthOne.add(10);
//        if (monthOne.contains(monthNumber)) {
//            return 1;
//        }
//        Set<Integer> monthTwo = new HashSet<>();
//        monthTwo.add(2);
//        monthTwo.add(5);
//        monthTwo.add(8);
//        monthTwo.add(11);
//        if (monthTwo.contains(monthNumber)) {
//            return 2;
//        }
//        Set<Integer> monthThree = new HashSet<>();
//        monthThree.add(3);
//        monthThree.add(6);
//        monthThree.add(9);
//        monthThree.add(23);
//        if (monthThree.contains(monthNumber)) {
//            return 3;
//        }
//        return 4;
//    }
//
//
//    /**
//     * 获取当前时间的名头是否是月末
//     *
//     * @return 月末
//     */
//    private String getMonthNum(LocalDate today) {
//        // 计算明天的日期
//        LocalDate tomorrow = today.plusDays(1);
//        // 获取明天所在月份的最后一天
//        LocalDate lastDayOfMonth = tomorrow.with(TemporalAdjusters.lastDayOfMonth());
//        // 直接比较明天和月末前几天的日期
//        if (tomorrow.equals(lastDayOfMonth)) {
//            return "月末第一天";
//        } else if (tomorrow.minusDays(1).equals(lastDayOfMonth)) {
//            return "月末第二天";
//        } else if (tomorrow.minusDays(2).equals(lastDayOfMonth)) {
//            return "月末第三天";
//        } else {
//            return "不是月末";
//        }
//    }


    @ApiOperation(value = "自动创建旗下任务", httpMethod = "GET")
    @RequestMapping(value = "/financeModelCreateTask", method = RequestMethod.GET)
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
        } catch (Exception e) {
            e.printStackTrace();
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
        log.info("{}项目开始通知", params);
        List<String> userCode = financeModelSons.stream().map(FinanceModelSon::getManagerCode).collect(Collectors.toList());
        String accessToken = baseService.getAccessToken();
        userCode.add(financeModel.getManagerCode());
        //String body = QwNoticeBodyUtils.cereteModelDetail(stringList, AgentId, "www.baidu.com","测试名称",1,"17日","220202020");
        String body = QwNoticeBodyUtils.cereteModelDetail(userCode, AgentId, "www.baidu.com", financeModel.getModelName(),
                financeModel.getLevel(), financeModel.getTimeNode(), financeModelDetail.getSn());
        FinanceTaskUtils.getPushNotice(accessToken, body, null);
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
     * 按照每日频率计算
     *
     * @param financeModel 模块数据
     * @return 日期时间
     */
    private Map<String, String> countDay(FinanceModel financeModel) throws ParseException {
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        Map<String, String> map = new HashMap<>();
        String time = DateUtil.format(DateUtil.offsetDay(new Date(), 1), "yyyy-MM-dd");
        map.put("earlyWarning", time + " " + financeModel.getEarlyWarning());
        map.put("nodeTime", time + " " + financeModel.getTimeNode());
        Date date = formatter.parse(time + " " + financeModel.getTimeNode());
        map.put("redWarn", String.valueOf(DateUtil.offsetMinute(date, 1)));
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


    public static void main(String[] args) {
        String dd1 = "07";
        String dd2 = "12";
        System.out.println(dd1);
        System.out.println(dd2);
        System.out.println(String.valueOf(Integer.parseInt(dd1)));
        System.out.println(String.valueOf(Integer.parseInt(dd2)));
    }
}
