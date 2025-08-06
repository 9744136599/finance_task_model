package com.haers.finance.controller.test;

import cn.hutool.core.date.DateUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.haers.finance.config.task.CronTaskRegistrar;
import com.haers.finance.config.task.SchedulingRunnable;
import com.haers.finance.constant.FinacneTaskConstant;
import com.haers.finance.entity.*;
import com.haers.finance.mapper.FinanceModelMapper;
import com.haers.finance.service.FinanceModelDetailService;
import com.haers.finance.service.FinanceModelSonDetailService;
import com.haers.finance.service.FinanceModelSonService;
import com.haers.finance.service.FinanceTaskLogService;
import com.haers.finance.utils.FinanceDateUtils;
import com.haers.finance.utils.FinanceTaskUtils;
import com.haers.finance.utils.RedisUtils;
import com.haers.finance.utils.SnowFlakeUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.modelmapper.PropertyMap;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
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
 * @Description 定时扫描符合创建任务的定时 频率日和月
 * @Author Zjt
 * @Date 2024/12/25 13:57
 */

//@Slf4j
//@Api(tags = "财务定时模块-定时任务测试API")
//@RestController
//@RequestMapping("/Test/task")
public class CreateProjectTaskController {
//    @Resource
//    private RedisUtils redisUtils;
//    @Resource
//    private FinanceModelMapper financeModelMapper;
//    @Resource
//    private FinanceModelSonService financeModelSonService;
//    @Resource
//    private FinanceModelDetailService financeModelDetailService;
//    @Resource
//    private FinanceModelSonDetailService financeModelSonDetailService;
//    @Resource
//    private FinanceTaskLogService financeTaskLogService;
//    @Autowired
//    private CronTaskRegistrar cronTaskRegistrar;
//
//    /**
//     * 每天晚上23点20分0秒执行获取第二天需要执行的推送项目
//     */
//    @ApiOperation(value = "定时自动创建模块和子任务", httpMethod = "POST")
//    @RequestMapping(value = "/createTime", method = RequestMethod.POST)
//    public void projectTask() {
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
//            return;
//        }
//        List<FinanceModelDetail> financeModelDetails = createModelDetail(financeModels);
//
//        List<Map<String, Object>> body = new ArrayList<>();
//        //生成待执行的定时任务
//        for (FinanceModel financeModel : financeModels) {
//            for (FinanceModelDetail fmd : financeModelDetails) {
//                if (Objects.equals(financeModel.getId(), fmd.getFinanceModeId())) {
//                    String cron = FinanceTaskUtils.getCron(financeModel.getFrequencyType(), financeModel.getPushTime());
//                    SchedulingRunnable task = new SchedulingRunnable(
//                            FinacneTaskConstant.FINANCE_TASK,
//                            FinacneTaskConstant.CREATE_MODEL_TIME,
//                            String.valueOf(financeModel.getId())
//                    );
//                    cronTaskRegistrar.addCronTask(task, cron);
//                    Map<String, Object> map = new HashMap<>();
//                    map.put("body", financeModel.getId());
//                    map.put("crom", cron);
//                    body.add(map);
//                    log.info("1231312312312", cron);
//                }
//            }
//        }
//        financeTaskLogService.save(new FinanceTaskLog(
//                4,
//                "定时扫描生成次日推送定时共生成" + financeModels.size() + "条定时",
//                "正常结束", JSONUtil.toJsonStr(body)
//        ));
//        log.info("定时扫描生成次日推送定时:结束");
//    }
//
//    /**
//     * 创建项目数据
//     *
//     * @param financeModels
//     * @return
//     */
//    private List<FinanceModelDetail> createModelDetail(List<FinanceModel> financeModels) {
//        log.info("模块化定时项目创建开始，供需创建{}条项目", financeModels.size());
//        int num = 0;
//        List<FinanceModelDetail> financeModelDetails = new ArrayList<>();
//        List<Long> modelIds = financeModels.stream().map(FinanceModel::getId).collect(Collectors.toList());
//        List<FinanceModelSon> financeModelSons = financeModelSonService.list(new QueryWrapper<FinanceModelSon>()
//                .in("model_id", modelIds));
//        ModelMapper modelMapper = new ModelMapper();
//        modelMapper.addMappings(new PropertyMap<FinanceModel, FinanceModelDetail>() {
//            @Override
//            protected void configure() {
//                skip().setCreateTime(null);
//                skip().setRedWarn(null);
//                skip().setEarlyWarning(null);
//                skip().setNodeTime(null);
//            }
//        });
//        modelMapper.getConfiguration().setMatchingStrategy(MatchingStrategies.STRICT);
//        List<FinanceModelDetail> financeModelDetailsAll = new ArrayList<>();
//        List<FinanceModelSonDetail> financeModelSonDetailsAll = new ArrayList<>();
//        for (FinanceModel f : financeModels) {
//            List<FinanceModelSon> financeModelSonList = financeModelSons.stream()
//                    .filter(i -> Objects.equals(i.getModelId(), f.getId())).collect(Collectors.toList());
//            FinanceModelDetail financeModelDetail = modelMapper.map(f, FinanceModelDetail.class);
//            try {
//                saveModelDetail(financeModelDetail, f);
//            } catch (Exception e) {
//                num++;
//                log.error("定时任务创建FinanceModelDetail计算定时时间字段报错,项目ID：{}", f.getId(), e);
//                financeTaskLogService.save(new FinanceTaskLog(
//                        4,
//                        "定时任务创建FinanceModelDetail计算定时时间字段报错",
//                        "异常", JSONUtil.toJsonStr(f.getId())
//                ));
//            }
//            List<FinanceModelSonDetail> financeModelSonDetails = saveModelSonDetail(financeModelSonList, financeModelDetail.getId(),
//                    financeModelDetail.getSn(), modelMapper);
//            financeModelDetailsAll.add(financeModelDetail);
//            financeModelSonDetailsAll.addAll(financeModelSonDetails);
//        }
//        financeModelDetailService.saveBatch(financeModelDetailsAll);
//        financeModelSonDetailService.saveBatch(financeModelSonDetailsAll);
//        log.info("模块化定时项目创建结束，实际创建{}条项目，创建失败{}条项目，详情查看定时日志数据库", financeModels.size(), num);
//        return financeModelDetailsAll;
//    }
//
//    /**
//     * 组装FinanceModelSonDetail
//     *
//     * @param financeModelSonList 数据来源
//     * @param id                  id
//     * @param sn                  编号
//     * @param modelMapper         转换器
//     * @return 返回内容
//     */
//    private List<FinanceModelSonDetail> saveModelSonDetail(List<FinanceModelSon> financeModelSonList, Long id, String sn, ModelMapper modelMapper) {
//        List<FinanceModelSonDetail> financeModelSonDetails = new ArrayList<>();
//        for (FinanceModelSon financeModelSon : financeModelSonList) {
//            FinanceModelSonDetail financeModelSonDetail = modelMapper.map(financeModelSon, FinanceModelSonDetail.class);
//            financeModelSonDetail.setId(SnowFlakeUtil.getId());
//            financeModelSonDetail.setModelId(id);
//            financeModelSonDetail.setActualStatus(1);
//            financeModelSonDetail.setActualType(0);
//            financeModelSonDetail.setSn(sn + "-" + financeModelSon.getCode());
//            financeModelSonDetails.add(financeModelSonDetail);
//        }
//        return financeModelSonDetails;
//    }
//
//    /**
//     * 组装FinanceModelDetail
//     *
//     * @param financeModelDetail 以copy的
//     * @param financeModel       来源数据
//     */
//    private void saveModelDetail(FinanceModelDetail financeModelDetail, FinanceModel financeModel) throws Exception {
//        financeModelDetail.setId(SnowFlakeUtil.getId());
//        financeModelDetail.setFinanceModeId(financeModel.getId());
//        financeModelDetail.setCreateTime(new Date());
//        financeModelDetail.setActualType(0);
//        financeModelDetail.setActualStatus(4);
//        financeModelDetail.setSn(getModelSn());
//        Map<String, String> mapDate = combinationTime(financeModel);
//        SimpleDateFormat dateFormatter = new SimpleDateFormat("yyyy-MM-dd HH:mm");
//        financeModelDetail.setRedWarn(dateFormatter.parse(mapDate.get("redWarn")));
//        financeModelDetail.setEarlyWarning(dateFormatter.parse(mapDate.get("earlyWarning")));
//        financeModelDetail.setNodeTime(dateFormatter.parse(mapDate.get("nodeTime")));
//        financeModelDetail.setTimeNodeNum(timeFormatMill(mapDate.get("nodeTime")));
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
//            return null;
//        }
//    }
//
//
//    /**
//     * 自动生成项目编号
//     *
//     * @return
//     */
//    String getModelSn() {
//        String time = DateUtil.format(new Date(), "yyyyMMdd");
//        Integer num = 1;
//        if (redisUtils.hasKey(time)) {
//            num = Integer.valueOf(String.valueOf(redisUtils.get(time)));
//            redisUtils.incr(time, 1);
//        } else {
//            redisUtils.set(time, 2, 86400);
//        }
//        return time + String.format("%05d", num);
//    }
//
//    /**
//     * 计算各执行的日期
//     *
//     * @param financeModel 模块数据对象
//     * @return 返回的时间
//     */
//    private Map<String, String> combinationTime(FinanceModel financeModel) throws Exception {
//        Map<String, String> map = new HashMap<>();
//        //每日频率
//        if (2 == financeModel.getFrequencyType()) {
//            map = countDay(financeModel);
//        }
//        //每月
//        if (0 == financeModel.getFrequencyType()) {
//            map = countMonth(financeModel);
//        }
//        //？每季和每月一样  暂定
//        if (1 == financeModel.getFrequencyType()) {
//            map = countMonth(financeModel);
//        }
//        return map;
//    }
//
//    /**
//     * 按照每日频率计算
//     *
//     * @param financeModel 模块数据
//     * @return 日期时间
//     */
//    private Map<String, String> countDay(FinanceModel financeModel) throws ParseException {
//        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm");
//        Map<String, String> map = new HashMap<>();
//        String time = DateUtil.format(DateUtil.offsetDay(new Date(), 1), "yyyy-MM-dd");
//        map.put("earlyWarning", time + " " + financeModel.getEarlyWarning());
//        map.put("nodeTime", time + " " + financeModel.getTimeNode());
//        Date date = formatter.parse(time + " " + financeModel.getTimeNode());
//        map.put("redWarn", String.valueOf(DateUtil.offsetMinute(date, 1)));
//        return map;
//    }
//
//    /**
//     * 按照每月频率计算
//     *
//     * @param financeModel 模块数据
//     * @return 日期时间
//     */
//    private Map<String, String> countMonth(FinanceModel financeModel) throws ParseException {
//        Map<String, String> map = new HashMap<>();
//        if (1 == financeModel.getPushTimeMonth()) {
//            map = timeTypeZero(financeModel);
//        } else {
//            map = timeTypeOne(financeModel);
//        }
//        return map;
//    }
//
//    /**
//     * 都为本月
//     */
//    private Map<String, String> timeTypeOne(FinanceModel financeModel) throws ParseException {
//        Map<String, String> map = new HashMap<>();
//        boolean flag = false;
//        if (0 == financeModel.getPushTimeMonth()) {
//            flag = true;
//        }
//        String time = null;
//        //earlyWarning
//        if (0 == financeModel.getEarlyWarningMonth()) {
//            time = DateUtil.format(new Date(), "yyyy-MM");
//            map.put("earlyWarning", time + "-" + FinanceTaskUtils.formatDateString(financeModel.getEarlyWarning()) + ":00");
//        } else {
//            time = DateUtil.format(DateUtil.offsetMonth(new Date(), 1), "yyyy-MM");
//            map.put("earlyWarning", time + "-" + FinanceTaskUtils.formatDateString(financeModel.getEarlyWarning()) + ":00");
//        }
//        //nodeTime
//        time = DateUtil.format(DateUtil.offsetMonth(new Date(), 1), "yyyy-MM");
//        String nodeTime = time + "-" + FinanceTaskUtils.formatDateString(financeModel.getTimeNode()) + ":00";
//        //redWarn
//        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//        Date date = formatter.parse(nodeTime);
//        String redTIme = DateUtil.format(DateUtil.offsetDay(date, 1), "yyyy-MM-dd") + " " + financeModel.getRedWarning();
//        map.put("redWarn", redTIme);
//        map.put("nodeTime", nodeTime);
//        return map;
//    }
//
//    /**
//     * 存在次本月
//     */
//    private Map<String, String> timeTypeZero(FinanceModel financeModel) throws ParseException {
//        Map<String, String> map = new HashMap<>();
//        boolean flag = false;
//        String time = DateUtil.format(new Date(), "yyyy-MM");
//        map.put("earlyWarning", time + "-" + FinanceTaskUtils.formatDateString(financeModel.getEarlyWarning()) + ":00");
//        //nodeTime
//        time = DateUtil.format(new Date(), "yyyy-MM");
//        String nodeTime = time + "-" + FinanceTaskUtils.formatDateString(financeModel.getTimeNode()) + ":00";
//        //redWarn
//        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//        Date date = formatter.parse(nodeTime);
//        String redTIme = DateUtil.format(DateUtil.offsetDay(date, 1), "yyyy-MM-dd") + " " + financeModel.getRedWarning();
//        map.put("redWarn", redTIme);
//        map.put("nodeTime", nodeTime);
//        return map;
//
//    }
//
//
//    /**
//     * 字符串改为毫秒级时间戳
//     *
//     * @param time
//     * @return
//     */
//    private Long timeFormatMill(String time) {
//        String pattern = "yyyy-MM-dd HH:mm";
//        SimpleDateFormat sdf = new SimpleDateFormat(pattern);
//        long timestamp = 0;
//        try {
//            Date date = sdf.parse(time);
//            timestamp = date.getTime();
//            System.out.println("毫秒级时间戳: " + timestamp);
//        } catch (ParseException e) {
//            e.printStackTrace();
//        }
//        return timestamp;
//    }

//
//    public static void main(String[] args) {
//        System.out.println(DateUtil.format(DateUtil.offsetDay(new Date(), 1), "dd"));
//    }
}
