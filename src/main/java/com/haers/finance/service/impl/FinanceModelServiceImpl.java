package com.haers.finance.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import com.baomidou.mybatisplus.extension.conditions.update.UpdateChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.haers.finance.Exception.ParamIsNullException;
import com.haers.finance.config.task.CronTaskRegistrar;
import com.haers.finance.config.task.SchedulingRunnable;
import com.haers.finance.dto.FinanceModelDto;
import com.haers.finance.entity.*;
import com.haers.finance.enums.BasePage;
import com.haers.finance.enums.Query;
import com.haers.finance.enums.Result;
import com.haers.finance.enums.ReturnCode;
import com.haers.finance.mapper.FinanceModelMapper;
import com.haers.finance.mapper.FinanceModelSonMapper;
import com.haers.finance.service.*;
import com.haers.finance.constant.FinacneTaskConstant;
import com.haers.finance.utils.FinanceTaskUtils;
import com.haers.finance.utils.QwNoticeBodyUtils;
import com.haers.finance.utils.RedisUtils;
import com.haers.finance.utils.SnowFlakeUtil;
import com.haers.finance.vo.FinanceModelPageVO;
import com.haers.finance.vo.FinanceUserCascade;
import com.haers.finance.vo.UploadVo;
import com.haers.finance.vo.poiVo.FinanceModelImportVo;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.modelmapper.PropertyMap;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author Zero
 * @since 2024年12月11日
 */
@Slf4j
@Service
public class FinanceModelServiceImpl extends ServiceImpl<FinanceModelMapper, FinanceModel> implements FinanceModelService {
    @Value("${key.uploadUrl}")
    private String uploadUrl;
    @Value("${qywx.AgentId}")
    private String agentId;
    @Resource
    private RedisUtils redisUtils;
    @Resource
    private BaseService baseService;
    @Resource
    private FinanceModelSonService financeModelSonService;
    @Resource
    private FinanceTaskService financeTaskService;
    @Autowired
    private CronTaskRegistrar cronTaskRegistrar;
    @Autowired
    private FinanceModelService financeModelService;
    @Autowired
    private FinanceModelMapper financeModelMapper;
    @Resource
    private FinanceUserService financeUserService;
    @Resource
    private FinanceModelSonMapper financeModelSonMapper;
    @Resource
    private FinanceModelFileService financeModelFileService;
    @Resource
    private FinanceModelDetailService financeModelDetailService;
    @Resource
    private FinanceModelSonDetailService financeModelSonDetailService;

    @Override
    public Result<?> createModel(FinanceModelDto financeModelDto, List<FinanceUser> financeUsers) {
        //组装FinanceModel数据
        ModelMapper modelMapper = new ModelMapper();
        modelMapper.getConfiguration().setMatchingStrategy(MatchingStrategies.STRICT);
        FinanceModel financeModel = modelMapper.map(financeModelDto, FinanceModel.class);

        financeModel.setManagerName(FinanceTaskUtils.getUserName(financeUsers, financeModel.getManagerCode(), "创建模块化定时任务-获取负责人"));
        //组装FInanceModelSon数据
        List<FinanceModelSon> financeModelSons = getSonModel(financeModelDto.getExecuteCode(), financeUsers);
        //获取执行人姓名列表
        List<String> sonsNams = financeModelSons.stream().map(FinanceModelSon::getManagerName).collect(Collectors.toList());
        financeModel.setExecuteNames(sonsNams.toString());
        if (2 != financeModel.getFrequencyType()) {
            if (-1 < financeModel.getPushTime().indexOf("天")) {
                financeModel.setPushTime(financeModel.getPushTime().replace("天", "天 "));
            } else {
                financeModel.setPushTime(financeModel.getPushTime().replace("日", "日 "));
            }
            if (-1 < financeModel.getTimeNode().indexOf("天")) {
                financeModel.setTimeNode(financeModel.getTimeNode().replace("天", "天 "));
            } else {
                financeModel.setTimeNode(financeModel.getTimeNode().replace("日", "日 "));
            }
            if (-1 < financeModel.getEarlyWarning().indexOf("天")) {
                financeModel.setEarlyWarning(financeModel.getEarlyWarning().replace("天", "天 "));
            } else {
                financeModel.setEarlyWarning(financeModel.getEarlyWarning().replace("日", "日 "));
            }
        }
        this.save(financeModel);
        //拼接
        financeModelSons.stream().forEach(financeModelSon -> financeModelSon.setModelId(financeModel.getId()));
        financeModelSonService.saveBatch(financeModelSons);
        //添加附件
        if (null != financeModelDto.getUploadVos() && 0 < financeModelDto.getUploadVos().size()) {
            log.info("添加附件内容，模块化ID：{}，附件名称：{}", financeModel.getId(), financeModelDto.getUploadVos());
            addFinanceFile(financeModel.getId(), financeModelDto, 0);
        }
        if (financeModel.getFrequencyType() == 2) {
            createDayModel(financeModel, financeModelSons);
        }
        //创建定时任务
        //getTaskModel(financeModel);
        log.info("创建模块化定时任务结束执行---状态码{}", ReturnCode.SUCCESS.getCode());
        return Result.succeed("创建完成！");
    }

    //频率为每日默认创建一条任务
    private void createDayModel(FinanceModel financeModel, List<FinanceModelSon> financeModelSons) {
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
        try {
            saveModelDetail(financeModelDetail, financeModel);
        } catch (Exception e) {
            log.error("创建模块化内容时，每日频率出错，错误信息：", e);
            return;
        }
        List<FinanceModelSonDetail> financeModelSonDetails = saveModelSonDetail(financeModelSons, financeModelDetail.getId(),
                financeModelDetail.getSn(), modelMapper);
        financeModelDetailService.save(financeModelDetail);
        financeModelSonDetailService.saveBatch(financeModelSonDetails);
    }

    /**
     * 添加附件
     *
     * @param id              模块化id
     * @param financeModelDto 创建模块化入参
     * @param type            标记 0新增，1修改操作
     */
    private void addFinanceFile(Long id, FinanceModelDto financeModelDto, Integer type) {
        if (type == 1) {
            financeModelFileService.deleteFinanceId(String.valueOf(id));
        }
        List<FinanceModelFile> financeModelFiles = new ArrayList<>();
        for (UploadVo u : financeModelDto.getUploadVos()) {
            FinanceModelFile financeModelFile = new FinanceModelFile(Long.valueOf(u.getId()), id, u.getFileName());
            financeModelFiles.add(financeModelFile);
        }
        financeModelFileService.saveBatch(financeModelFiles);
    }

    /**
     * 分页获取所有Model表格
     *
     * @return
     */
    @Override
    public Result<?> getAllModelPage(Query query) {
        String[] executeNames = null;
        String[] managerNames = null;
        // 创建Page对象用于分页
        Page<FinanceModelPageVO> page = new Page<>(query.getOffset(), query.getPageSize());
        if (null != query.getExecuteName() && 0 < query.getExecuteName().length) {
            executeNames = query.getExecuteName();
        }
        if (null != query.getManagerName() && 0 < query.getManagerName().length()) {
            managerNames = query.getManagerName().split(",");
        }
        // 执行分页查询
        Page<FinanceModelPageVO> resultPage = financeModelMapper.selectPageModel(page, query, managerNames, executeNames);
        List<FinanceModelPageVO> records = resultPage.getRecords();
        records.stream().forEach(s -> {
            s.setOrderIndex(records.indexOf(s));
            s.setFrequencyTypeStr(s.getFrequencyType() == 0 ? "每月" : s.getFrequencyType() == 1 ? "每季" : "每日");
        });
        //获取附件名称  以及下载链接
//        getFileNameAndUrl(records);
        return Result.succeed(BasePage.init(resultPage));
    }

    private void getFileNameAndUrl(List<FinanceModelPageVO> records) {
        List<Long> fileIds = records.stream().map(FinanceModelPageVO::getFileUpload).collect(Collectors.toList());
        List<FinanceModelFile> financeModelFiles = financeModelFileService.getIdList(fileIds);
        if (null == financeModelFiles || 0 >= financeModelFiles.size()) {
            return;
        }
        Map<String, FinanceModelFile> nodeMap = FinanceTaskUtils.getEntityMapFinanceModelFile(financeModelFiles);
        for (FinanceModelPageVO f : records) {
            if (null == f.getFileUpload()) {
                continue;
            }
            FinanceModelFile financeModelFile = nodeMap.get(String.valueOf(f.getId()));
            f.setFileUploadName(financeModelFile.getFileName());
            f.setFileUploadUrl(uploadUrl + f.getFileUpload());
        }
    }

    @Override
    public Result<?> updateModel(FinanceModelDto financeModelDto, List<FinanceUser> financeUsers) {
        //组装FinanceModel数据
        ModelMapper modelMapper = new ModelMapper();
        modelMapper.getConfiguration().setMatchingStrategy(MatchingStrategies.STRICT);
        FinanceModel financeModel = modelMapper.map(financeModelDto, FinanceModel.class);

        financeModel.setManagerName(FinanceTaskUtils.getUserName(financeUsers, financeModel.getManagerCode(), "创建模块化定时任务-获取负责人"));
        //组装FInanceModelSon数据
        List<FinanceModelSon> financeModelSons = getSonModel(financeModelDto.getExecuteCode(), financeUsers);
        //获取执行人姓名列表
        List<String> sonsNams = financeModelSons.stream().map(FinanceModelSon::getManagerName).collect(Collectors.toList());
        financeModel.setExecuteNames(sonsNams.toString());
        if (2 != financeModel.getFrequencyType()) {
            if (-1 < financeModel.getPushTime().indexOf("天")) {
                financeModel.setPushTime(financeModel.getPushTime().replace("天", "天 "));
            } else {
                financeModel.setPushTime(financeModel.getPushTime().replace("日", "日 "));
            }
            if (-1 < financeModel.getTimeNode().indexOf("天")) {
                financeModel.setTimeNode(financeModel.getTimeNode().replace("天", "天 "));
            } else {
                financeModel.setTimeNode(financeModel.getTimeNode().replace("日", "日 "));
            }
            if (-1 < financeModel.getEarlyWarning().indexOf("天")) {
                financeModel.setEarlyWarning(financeModel.getEarlyWarning().replace("天", "天 "));
            } else {
                financeModel.setEarlyWarning(financeModel.getEarlyWarning().replace("日", "日 "));
            }
        }
        FinanceModel financeModelUp = this.getById(financeModelDto.getId());
        financeModel.setId(financeModelUp.getId());
        financeModel.setFrequencyType(financeModelUp.getFrequencyType());
        delFinanceModelSon(financeModel.getId());
        this.updateById(financeModel);
        //拼接
        financeModelSons.stream().forEach(financeModelSon -> financeModelSon.setModelId(financeModel.getId()));
        financeModelSonService.saveBatch(financeModelSons);
        if (null != financeModelDto.getUploadVos() && 0 < financeModelDto.getUploadVos().size()) {
            log.info("修改-添加附件内容，模块化ID：{}，附件名称：{}", financeModel.getId(), financeModelDto.getUploadVos());
            addFinanceFile(financeModel.getId(), financeModelDto, 1);
        }
        log.info("修改模块化定时任务结束执行---状态码{}", ReturnCode.SUCCESS.getCode());
        return Result.succeed("创建完成！");
    }

    /**
     * 删除模块下执行人
     *
     * @param id 模块id
     */
    private void delFinanceModelSon(Long id) {
        List<FinanceModelSon> financeModelSons = financeModelSonService.list(new QueryWrapper<FinanceModelSon>()
                .eq("model_id", id)
        );
        financeModelSons.forEach(f -> f.setIsDel(1));
        financeModelSonService.updateBatchById(financeModelSons);
    }

    @Override
    public Result<?> delModel(String id) {
        FinanceModel financeModel = this.getById(id);
        if (null == financeModel) {
            log.error("删除模块化定时任务未找到该模块，结束---入参{}", id);
            return Result.failed(ReturnCode.PARAM_ERROR);
        }
        financeModel.setIsDel(1);
        financeModel.setUpdateTime(new Date());
        List<FinanceModelSon> financeModelSons = financeModelSonService.list(
                new LambdaQueryWrapper<FinanceModelSon>()
                        .eq(FinanceModelSon::getModelId, financeModel.getId())
        );
        boolean flag = this.updateById(financeModel);
        log.info("删除模块化定时任务执行结束---入参{}", id);
        //开始通知
        List<String> userCodes = new ArrayList<>();
        userCodes.add(financeModel.getManagerCode());
        List<String> sonUserCodes = financeModelSons.stream().map(FinanceModelSon::getManagerCode).collect(Collectors.toList());
        userCodes.addAll(sonUserCodes);
        String accessToken = baseService.getAccessToken();
        String body = QwNoticeBodyUtils.delNoticeModelBody(userCodes, agentId, financeModel.getModelName());
        FinanceTaskUtils.getPushNotice(accessToken, body, null);
        financeModelFileService.deleteFinanceId(id);
        return flag ? Result.succeed("删除成功！") : Result.failed(ReturnCode.ERROR);
    }

    @Override
    public Result<?> switchEmail(String id, String type) {
        FinanceModel financeModel = this.getById(id);
        if (null == financeModel) {
            return Result.failed(ReturnCode.SELECT_NULL_ERROR);
        }
        financeModel.setEmailType(Integer.parseInt(type));
        this.updateById(financeModel);
        return Result.succeed("完成");
    }

    @Override
    public Result<?> switchType(String id, String type) {
        FinanceModel financeModel = this.getById(id);
        if (null == financeModel) {
            return Result.failed(ReturnCode.SELECT_NULL_ERROR);
        }
        financeModel.setStatus(Integer.parseInt(type));
        this.updateById(financeModel);
        return Result.succeed("完成");
    }


    @Override
    public List<FinanceModelImportVo> FinanceModelImportList() {
        List<FinanceModel> financeModels = this.list(
                new QueryWrapper<FinanceModel>()
                        .eq("is_del", 0)
        );
        List<Long> idS = financeModels.stream().map(FinanceModel::getId).collect(Collectors.toList());
        List<FinanceModelSon> financeModelSons = financeModelSonService.list(
                new QueryWrapper<FinanceModelSon>()
                        .eq("is_del", 0).in("model_id", idS)
        );
        return getFinanceModelImportVo(financeModels, financeModelSons);
    }

    @Override
    public Result<?> batchModel(List<FinanceModelImportVo> financeModelImportVos) {
        //提取用户
        Set<String> userCode = obtainUserCode(financeModelImportVos);
        List<FinanceUser> financeUsers = financeUserService.list(
                new QueryWrapper<FinanceUser>()
                        .eq("is_del", 0)
                        .in("work_code", userCode)
        );
        if (userCode.size() != financeUsers.size()) {
            List<String> codes = financeUsers.stream().map(FinanceUser::getWorkCode).collect(Collectors.toList());
            log.info("批量导入模块化模板支持新增、修改,获取工号角色有误，模板工号集合：{}，库中工号内容：{}", userCode, codes);
            return Result.failed(ReturnCode.PARAM_ERROR.getCode(), "填写的负责人/执行人工号有误，请检查！");
        }
        //处理修改的部分，一律按照修改处理
        List<FinanceModelImportVo> upImportVo = financeModelImportVos.stream()
                .filter(i -> i.getId() != null).collect(Collectors.toList());
        Integer numUpdate = upBatchModel(upImportVo, financeUsers);
        List<Long> ids = upImportVo.stream().map(FinanceModelImportVo::getId).collect(Collectors.toList());
        //删除表中没有的模块
        Integer delNum = this.baseMapper.isDelModel(ids);
        //删除表中没有的模块的附件
        //financeModelFileService.isDelModel(ids);
        //处理新增部分
        List<FinanceModelImportVo> saveImportVo = financeModelImportVos.stream()
                .filter(i -> i.getId() == null).collect(Collectors.toList());
        Integer numSave = saveBatchModel(saveImportVo, financeUsers);
        log.info("批量导入模块化模板支持新增、修改------end，共新增{}条数据，共修改{}条数据，共删除{}条数据", numSave, numUpdate, delNum);
        return Result.succeed("完成");
    }

    private Integer saveBatchModel(List<FinanceModelImportVo> saveImportVo, List<FinanceUser> financeUsers) {
        List<FinanceModel> financeModels = new ArrayList<>(saveImportVo.size());
        List<FinanceModelSon> financeModelSons = new ArrayList<>();
        for (FinanceModelImportVo financeModelImportVo : saveImportVo) {
            FinanceModel f = new FinanceModel();
            BeanUtils.copyProperties(financeModelImportVo, f);
            f.setId(SnowFlakeUtil.getId());
            f.setManagerCode(financeModelImportVo.getManagerName());
            f.setManagerName(FinanceTaskUtils.getUserName(financeUsers, f.getManagerCode(), ""));
            String[] codeUser = financeModelImportVo.getExecuteNames().split(",");
            List<FinanceModelSon> financeModelSonList = getSonModel(codeUser, financeUsers);
            financeModelSonList.stream().forEach(financeModelSon -> financeModelSon.setModelId(f.getId()));
            financeModelSons.addAll(financeModelSonList);
            f.setExecuteNames(financeModelSonList.stream().map(FinanceModelSon::getManagerName).collect(Collectors.joining(",")));
            f.setEmailType(1);
            f.setStatus(0);
            financeModels.add(f);
        }
        financeModelSonService.saveBatch(financeModelSons);
        financeModelService.saveBatch(financeModels);
        return financeModels.size();
    }

    /**
     * 处理修改部分的
     *
     * @param upImportVo
     * @param financeUsers
     * @return
     */
    private Integer upBatchModel(List<FinanceModelImportVo> upImportVo, List<FinanceUser> financeUsers) {
        List<FinanceModel> financeModels = new ArrayList<>(upImportVo.size());
        List<FinanceModelSon> financeModelSons = new ArrayList<>();
        for (FinanceModelImportVo financeModelImportVo : upImportVo) {
            FinanceModel f = new FinanceModel();
            BeanUtils.copyProperties(financeModelImportVo, f);
            f.setManagerCode(financeModelImportVo.getManagerName());
            f.setManagerName(FinanceTaskUtils.getUserName(financeUsers, f.getManagerCode(), ""));
            String[] codeUser = financeModelImportVo.getExecuteNames().split(",");
            List<FinanceModelSon> financeModelSonList = getSonModel(codeUser, financeUsers);
            financeModelSonList.stream().forEach(financeModelSon -> financeModelSon.setModelId(f.getId()));
            financeModelSons.addAll(financeModelSonList);
            f.setExecuteNames(financeModelSonList.stream().map(FinanceModelSon::getManagerName).collect(Collectors.joining(",")));
            f.setEmailType(1);
            f.setStatus(0);
            financeModels.add(f);
        }
        financeModelSonService.isDel();
        financeModelSonService.saveBatch(financeModelSons);
        financeModelService.updateBatchById(financeModels);
        return financeModels.size();
    }

    /**
     * 获取FinanceModelSon
     *
     * @param s
     * @param financeUsers
     * @return
     */
    private FinanceModelSon obtainFinanceModelSon(String s, List<FinanceUser> financeUsers) {
        List<FinanceUser> collect = financeUsers.stream().filter(i -> i.getWorkCode().equals(s)).collect(Collectors.toList());
        return null;
    }

    /**
     * 提取FinanceModelImportVo中的所有用户code
     *
     * @param financeModelImportVos 参数
     * @return code集合
     */
    private Set<String> obtainUserCode(List<FinanceModelImportVo> financeModelImportVos) {
        Set<String> userCode = new HashSet<>();
        for (FinanceModelImportVo fv : financeModelImportVos) {
            userCode.add(fv.getManagerName());
            String[] code = fv.getExecuteNames().split(",");
            userCode.addAll(Arrays.asList(code));
        }
        return userCode;
    }

    private List<FinanceModelImportVo> getFinanceModelImportVo(List<FinanceModel> financeModels,
                                                               List<FinanceModelSon> financeModelSons) {
        List<FinanceModelImportVo> financeModelImportVos = new ArrayList<>();
        for (int i = 0; i < financeModels.size(); i++) {
            FinanceModelImportVo financeModelImportVo = obtainFinanceModelImportVo(financeModels.get(i), financeModelSons);
            financeModelImportVo.setNum(String.valueOf(i + 1));
            financeModelImportVos.add(financeModelImportVo);
        }
        return financeModelImportVos;
    }

    /**
     * 获取FinanceModelImportVo内容
     *
     * @param fm               模块化内容
     * @param financeModelSons 人员
     * @return FinanceModelImportVo
     */
    private FinanceModelImportVo obtainFinanceModelImportVo(FinanceModel fm, List<FinanceModelSon> financeModelSons) {
        FinanceModelImportVo financeModelImportVo = new FinanceModelImportVo();
        BeanUtils.copyProperties(fm, financeModelImportVo);
        financeModelImportVo.setManagerName(fm.getManagerCode());
        List<FinanceModelSon> modelUsers = financeModelSons.stream()
                .filter(i -> i.getModelId().equals(fm.getId())).collect(Collectors.toList());
        List<String> userCodes = modelUsers.stream().map(FinanceModelSon::getManagerCode).collect(Collectors.toList());
        financeModelImportVo.setExecuteNames(String.join(",", userCodes));
//        if (-1 != fm.getPushTimeMonth()) {
//            financeModelImportVo.setPushTimeMonthVo(fm.getPushTimeMonth());
//        }
//        if (-1 != fm.getEarlyWarningMonth()) {
//            financeModelImportVo.setEarlyWarningMonthVo(fm.getEarlyWarningMonth());
//        }
//        financeModelImportVo.setPushTimeMonthVo(fm.getPushTimeMonth());
//        financeModelImportVo.setEarlyWarningMonthVo(fm.getEarlyWarningMonth());
//
//        if (1 == fm.getFrequencyType()) {
//            financeModelImportVo.setQuarterVo(fm.getQuarter());
//        }
        return financeModelImportVo;
    }

    /**
     * 新创建模块后设置定时任务
     * 需创建俩个定时。
     * 定时1：到点自动创建项目和子任务
     * 定时2：到预设时间点检查完成情况并更改状态发起通知
     *
     * @param financeModel 主体数据
     */
    private void getTaskModel(FinanceModel financeModel) {
        log.info("创建模块化定时任务---创建定时任务，参数{}", financeModel.toString());
        List<FinanceTask> financeTasks = new ArrayList<>();
        try {
            financeTasks = getRegularTask(financeModel);
        } catch (Throwable e) {
            e.printStackTrace();
            log.error("创建模块化定时任务---创建定时任务，生成CRON错误，错误信息：", e.fillInStackTrace());
            //错误回退
            updateModelIsdel(financeModel);
            return;
        }
        if (0 >= financeTasks.size()) {
            log.info("创建模块化定时任务---创建定时任务失败，状态码{}，参数{}", ReturnCode.PARAM_FREQUENCY_TASK.getCode(), financeModel);
            throw new ParamIsNullException(ReturnCode.PARAM_FREQUENCY_TASK.getCode(), ReturnCode.PARAM_FREQUENCY_TASK.getValue());
        }
        financeTaskService.saveBatch(financeTasks);
        for (FinanceTask financeTask : financeTasks) {
            SchedulingRunnable task = new SchedulingRunnable(financeTask.getBeanName(), financeTask.getMethodName(), financeTask.getMethodParams());
            cronTaskRegistrar.addCronTask(task, financeTask.getCronExpression());
            log.info("创建模块化定时任务---定时任务：{}已加载完成。", financeTask.getCronDescribe());
        }
    }

    /**
     * 创建定时报错，删除已创建的模块
     *
     * @param financeModel 数据
     */
    private void updateModelIsdel(FinanceModel financeModel) {
        financeModel.setIsDel(1);
        financeModelService.updateById(financeModel);
        FinanceModelSon financeModelSon = new FinanceModelSon();
    }


    private List<FinanceTask> getRegularTask(FinanceModel financeModel) throws Throwable {
        log.info("创建模块化定时任务---创建定时任务----定时1:自动创建任务及子任务");
        List<FinanceTask> list = new ArrayList<>();
        //1.定时创建项目和子任务
        String cronTaskCreateModel = FinanceTaskUtils.getCron(financeModel.getFrequencyType(), financeModel.getPushTime());
        list.add(generateFinance(cronTaskCreateModel, financeModel.getId() + "项目模块自动创建模块和子任务",
                FinacneTaskConstant.CREATE_MODEL_TIME, String.valueOf(financeModel.getId())));
        //2.创建预警日定时扫描通知
        log.info("创建模块化定时任务---创建定时任务----定时2:预警日任务");
        String cronEarlyWarning = FinanceTaskUtils.getCron(financeModel.getFrequencyType(), financeModel.getEarlyWarning());
        list.add(generateFinance(cronEarlyWarning, financeModel.getId() + "项目模块所属预警扫描",
                FinacneTaskConstant.WARNING_CHECK, String.valueOf(financeModel.getId())));
        //3.创建红灯日
        log.info("创建模块化定时任务---创建定时任务----定时3:节点日任务");
        String cronRedWarning = FinanceTaskUtils.getCronTimeNode(financeModel.getFrequencyType(), financeModel.getTimeNode());
        list.add(generateFinance(cronRedWarning, financeModel.getId() + "项目模块所属节点日扫描",
                FinacneTaskConstant.RED_NODE_CHECK, String.valueOf(financeModel.getId())));
        return list;
    }

    /**
     * @param cron   表达式
     * @param msg    描述
     * @param method 执行的方法
     * @param params 执行的参数
     * @return 定时Bean
     */
    private FinanceTask generateFinance(String cron, String msg, String method, String params) {
        return new FinanceTask(cron, msg, FinacneTaskConstant.FINANCE_TASK, method, params);
    }

    /**
     * @param executeCode 执行人code集合
     * @return 数据体
     */
    private List<FinanceModelSon> getSonModel(String[] executeCode, List<FinanceUser> financeUsers) {
        List<FinanceModelSon> financeModelSons = new ArrayList<>();
        if (!isNumeric(executeCode[0])) {
            log.info("创建模块化定时任务---该次创建执行者为整个部门，执行人参数{}", executeCode);
            return getdepartment(executeCode);
        }
        int i = 1;
        for (String s : executeCode) {
            FinanceModelSon financeModelSon = new FinanceModelSon();
            financeModelSon.setCode(String.format("%02d", i));
            financeModelSon.setManagerCode(s);
            financeModelSon.setManagerName(FinanceTaskUtils.getUserName(financeUsers, s, "创建模块化定时任务-子任务-获取执行人"));
            financeModelSons.add(financeModelSon);
            i++;
        }
        return financeModelSons;
    }

    /**
     * @param executeCode 部门code
     * @return 数据体
     */
    private List<FinanceModelSon> getdepartment(String[] executeCode) {
        List<FinanceModelSon> financeModelSons = new ArrayList<>();
        List<FinanceUser> financeUsers = financeUserService.list(
                new QueryWrapper<FinanceUser>()
                        .eq("department_code", executeCode[0])
                        .eq("is_del", 0)
        );
        int i = 1;
        for (FinanceUser s : financeUsers) {
            FinanceModelSon financeModelSon = new FinanceModelSon();
            financeModelSon.setCode(String.format("%02d", i));
            financeModelSon.setManagerCode(s.getWorkCode());
            financeModelSon.setManagerName(s.getWorkName());
            financeModelSons.add(financeModelSon);
            i++;
        }
        return financeModelSons;
    }

    public boolean isNumeric(String str) {
        return str.matches("^\\d+$");
    }

    private void saveModelDetail(FinanceModelDetail financeModelDetail, FinanceModel financeModel) throws Exception {
        financeModelDetail.setId(SnowFlakeUtil.getId());
        financeModelDetail.setFinanceModeId(financeModel.getId());
        financeModelDetail.setCreateTime(new Date());
        //edti by update 240114默认创建为灰灯
        financeModelDetail.setActualType(4);
        financeModelDetail.setActualStatus(4);
        financeModelDetail.setSn(getModelSn());
        Map<String, String> mapDate = combinationTime(financeModel);
        SimpleDateFormat dateFormatter = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        financeModelDetail.setRedWarn(dateFormatter.parse(mapDate.get("redWarn")));
        financeModelDetail.setEarlyWarning(dateFormatter.parse(mapDate.get("earlyWarning")));
        financeModelDetail.setNodeTime(dateFormatter.parse(mapDate.get("nodeTime")));
        financeModelDetail.setTimeNodeNum(timeFormatMill(mapDate.get("nodeTime")));
//        financeModelDetail.setFileUpload(financeModel.getFileUpload());
    }

    /**
     * 组装FinanceModelSonDetail
     *
     * @param financeModelSonList 数据来源
     * @param id                  id
     * @param sn                  编号
     * @param modelMapper         转换器
     * @return 返回内容
     */
    private List<FinanceModelSonDetail> saveModelSonDetail(List<FinanceModelSon> financeModelSonList, Long id, String sn, ModelMapper modelMapper) {
        List<FinanceModelSonDetail> financeModelSonDetails = new ArrayList<>();
        for (FinanceModelSon financeModelSon : financeModelSonList) {
            FinanceModelSonDetail financeModelSonDetail = modelMapper.map(financeModelSon, FinanceModelSonDetail.class);
            financeModelSonDetail.setId(SnowFlakeUtil.getId());
            financeModelSonDetail.setModelId(id);
            financeModelSonDetail.setActualStatus(1);
            //edti by update 240114默认创建为灰灯
            financeModelSonDetail.setActualType(4);
            financeModelSonDetail.setSn(sn + "-" + financeModelSon.getCode());
            financeModelSonDetails.add(financeModelSonDetail);
        }
        return financeModelSonDetails;
    }


    private String getModelSn() {
        String time = DateUtil.format(DateUtil.offsetDay(new Date(), 0), "yyyyMMdd");
        Integer num = 1;
        if (redisUtils.hasKey(time)) {
            num = Integer.valueOf(String.valueOf(redisUtils.get(time)));
            redisUtils.incr(time, 1);
        } else {
            redisUtils.set(time, 2, 86400);
        }
        return time + String.format("%05d", num);
    }

    private Map<String, String> combinationTime(FinanceModel financeModel) throws Exception {
        Map<String, String> map = new HashMap<>();
        //每日频率
        if (2 == financeModel.getFrequencyType()) {
            map = countDay(financeModel);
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
