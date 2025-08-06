package com.haers.finance.service.impl;

import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.haers.finance.dto.FinanceModelSonDetailDto;
import com.haers.finance.entity.CompleteFile;
import com.haers.finance.entity.FinanceModelDetail;
import com.haers.finance.entity.FinanceModelSonDetail;
import com.haers.finance.entity.FinanceUser;
import com.haers.finance.enums.BasePage;
import com.haers.finance.enums.Query;
import com.haers.finance.enums.Result;
import com.haers.finance.enums.ReturnCode;
import com.haers.finance.mapper.FileDetailMapper;
import com.haers.finance.mapper.FinanceModelSonDetailMapper;
import com.haers.finance.utils.EmailUtils;
import com.haers.finance.vo.UploadVo;
import com.haers.finance.vo.poiVo.FinanceModelSonDetailPoiVo;
import com.haers.finance.service.*;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.haers.finance.utils.FinanceTaskUtils;
import com.haers.finance.utils.QwNoticeBodyUtils;
import com.haers.finance.vo.FinanceModelSonDetailVo;
import com.haers.finance.vo.ViewSonCommitVo;
import com.sun.org.apache.regexp.internal.RE;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

import static com.haers.finance.utils.IpageConvert.pageVoCovert;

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
public class FinanceModelSonDetailServiceImpl extends ServiceImpl<FinanceModelSonDetailMapper, FinanceModelSonDetail> implements FinanceModelSonDetailService {
    @Value("${key.uploadUrl}")
    private String uploadUrl;
    @Value("${qywx.AgentId}")
    private String AgentId;
    @Value("${qywx.urlNotice}")
    private String urlNotice;
    @Resource
    private FinanceModelDetailService financeModelDetailService;
    @Resource
    private FinanceModelService financeModelService;
    @Resource
    private CompleteFileService completeFileService;
    @Resource
    private FileDetailMapper fileDetailMapper;
    @Resource
    private BaseService baseService;
    @Resource
    private FinanceUserService financeUserService;

    @Override
    public Result<?> sonCommit(FinanceModelSonDetailDto financeModelSonDetailDto) {
        FinanceModelSonDetail financeModelSonDetail = this.getById(financeModelSonDetailDto.getFinanceModelSonDetailId());
        if (null == financeModelSonDetail) {
            log.info("子任务提交完成结束执行，未找到未找到该子任务，参数：{}", financeModelSonDetailDto.toString());
            return Result.failed(ReturnCode.PARA_ERROR.getCode(), "未找到该子任务。");
        }
        FinanceModelDetail financeModelDetail = financeModelDetailService.getById(financeModelSonDetail.getModelId());
        if (null == financeModelDetail) {
            log.error("子任务提交完成结束执行，未找到未找到该子任务所属的项目，参数：{}", financeModelSonDetail.toString());
            return Result.failed(ReturnCode.PARA_ERROR.getCode(), "未找到该子任务所属的项目。");

        }

        if (null == financeModelSonDetailDto.getCommitText() || 512 < financeModelSonDetailDto.getCommitText().length()) {
            log.error("子任务提交完成结束执行，子任务完成说明为空或超出最大字符数，参数：{}", financeModelSonDetail.toString());
            return Result.failed(ReturnCode.PARA_NULL.getCode(), "完成说明为空或超出最大字符数。");

        }
        if (1 == financeModelDetail.getActiveClose()) {
            return Result.failed(ReturnCode.PARA_ERROR.getCode(), "该子任务所属的项目已关闭，该操作无效");
        }

        Integer type = completionTime(financeModelDetail.getTimeNodeNum());
        Date time = new Date();
        if (verifyExpiration(DateUtil.month(financeModelSonDetail.getCreateTime()), DateUtil.month(time))) {
            financeModelSonDetail.setActualTime(DateUtil.format(new Date(), "MM月dd日HH:mm"));
        } else {
            financeModelSonDetail.setActualTime(DateUtil.format(new Date(), "dd日HH:mm"));
        }
        financeModelSonDetail.saveCommit(type, financeModelSonDetailDto.getCommitText());
        this.updateById(financeModelSonDetail);
        List<FinanceModelSonDetail> financeModelSonDetails = this.list(
                new QueryWrapper<FinanceModelSonDetail>()
                        .eq("model_id", financeModelSonDetail.getModelId())
                        .eq("actual_status", "1")
        );
        if (null == financeModelSonDetails || 0 >= financeModelSonDetails.size()) {
            log.info("子任务提交完成,经判定该任务为当前项目最后一个完成任务，更新该项目整体状态-开始");
            updateFinanceModelDetail(financeModelDetail, type);
        }
        //提交前检查是否存在附件，入存在，删除
        List<CompleteFile> completeFileList = completeFileService.list(
                new QueryWrapper<CompleteFile>().eq("is_del", 0).eq("finance_model_son_detail_id", financeModelSonDetail.getId())
        );
        if (null != completeFileList && 0 < completeFileList.size()) {
            completeFileList.stream().peek(i -> i.setIsDel(1)).collect(Collectors.toList());
            completeFileService.updateBatchById(completeFileList);
        }
        List<CompleteFile> completeFiles = new ArrayList<>();
        for (UploadVo u : financeModelSonDetailDto.getUploadVos()) {
            CompleteFile c = new CompleteFile(financeModelDetail.getId(),
                    financeModelSonDetail.getId(),
                    Long.valueOf(u.getId()),
                    u.getPath(),
                    u.getFileName()
            );
            completeFiles.add(c);
        }
        //更新附件表
        completeFileService.saveBatch(
                completeFiles
        );
        log.info("子任务提交完成结束执行,执行状态{}。", ReturnCode.SUCCESS.getCode());
        return Result.succeed(ReturnCode.SUCCESS.getValue());
    }

    @Override
    public Result<?> pageList(Query query) {
        Page<FinanceModelSonDetail> page = new Page<>(query.getOffset(), query.getPageSize());
        if (null != query.getManagerName() && 0 < query.getManagerName().length()) {
            query.setManagerNamesCode(query.getManagerName().split(","));
        }
        Page<FinanceModelSonDetail> resultPage = this.baseMapper.pageList(page, query, query.getManagerNamesCode(), query.getExecuteName());
        if (null == resultPage.getRecords() || 0 >= resultPage.getRecords().size()) {
            log.info("获取所有子任务列表结束，参数:{}，未找到符合要求的数据内容", query.toString());
            return Result.succeed(BasePage.init(resultPage));
        }
        // 获取查询结果记录列表
        List<Long> modelDetailIds = resultPage.getRecords().stream().map(FinanceModelSonDetail::getModelId).collect(Collectors.toList());
        List<FinanceModelDetail> financeModelDetails = financeModelDetailService.list(
                new QueryWrapper<FinanceModelDetail>().in("id", modelDetailIds)
        );
        IPage<FinanceModelSonDetailVo> financeModelSonDetailVoIPage = pageVoCovert(resultPage, FinanceModelSonDetailVo.class, "分页获取子任务列表");
        for (FinanceModelSonDetailVo f : financeModelSonDetailVoIPage.getRecords()) {
            for (FinanceModelDetail fmd : financeModelDetails) {
                if (Objects.equals(fmd.getId(), f.getModelId())) {
                    f.pageList(fmd.getSn(), fmd.getModelName(), fmd.getTimeNode(), fmd.getManagerName(), fmd.getUploadRequirements(), fmd.getRemark(), fmd.getFillingRequirements(), fmd.getLevel());
                    break;
                }
            }
        }
        log.info("获取所有子任务列表结束，状态码{}。", ReturnCode.SUCCESS.getCode());
        return Result.succeed(BasePage.init(financeModelSonDetailVoIPage));
    }


    @Override
    public Result<?> viewSpecifiedCommit(String id) {
//        id为子任务id，根据id从financeModelSonDetail查出对应的项目编号(字段为model_id)，再根据项目id从financeModelDetail查出对应的项目状态active_close
        FinanceModelSonDetail financeModelSonDetail = this.getById(id);
        Long modelId = financeModelSonDetail.getModelId();
        FinanceModelDetail financeModelDetail = financeModelDetailService.getById(modelId);
        if (financeModelDetail.getActiveClose() == 1) {
            return Result.failed(ReturnCode.PARA_ERROR.getCode(), "该子任务所属的项目已关闭，该操作无效");
        }
        ViewSonCommitVo viewSonCommitVo = new ViewSonCommitVo();
        viewSonCommitVo.setCommitText(financeModelSonDetail.getCommitText());
        List<CompleteFile> list = completeFileService.list(
                new LambdaQueryWrapper<CompleteFile>()
                        .eq(CompleteFile::getFinanceModelSonDetailId, id)
                        .eq(CompleteFile::getIsDel, 0)
        );
        List<Map<String, String>> files = new ArrayList<>();
        for (CompleteFile c : list) {
            Map<String, String> map = new HashMap<>();
            map.put("fileName", c.getFileName());
            map.put("path", uploadUrl + c.getUploadId());
            map.put("id", String.valueOf(c.getId()));
            files.add(map);
        }
        viewSonCommitVo.setFiles(files);
        return Result.succeed(viewSonCommitVo);
    }

    @Override
    public List<FinanceModelSonDetailPoiVo> selectDetailAndSon(Query query, FinanceModelDetail financeModelDetail) {
        LambdaQueryWrapper<FinanceModelSonDetail> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(FinanceModelSonDetail::getModelId, query.getId()).eq(FinanceModelSonDetail::getIsDel, 0);
        if ((null != query.getEndTime() && 0 < query.getEndTime().length()) && (null != query.getStartTime() && 0 < query.getStartTime().length())) {
            queryWrapper.between(FinanceModelSonDetail::getCreateTime, query.getStartTime(), query.getEndTime());
        }

        if (null != query.getExecuteNames() && 0 < query.getExecuteNames().length()) {
            List<String> codes = new ArrayList<>();
            String[] names = query.getExecuteNames().split(",");
            for (String s : names) {
                codes.add(s);
            }
            queryWrapper.in(FinanceModelSonDetail::getManagerName, codes);
        }
        List<FinanceModelSonDetail> financeModelSonDetails = this.list(queryWrapper);
        if (null == financeModelSonDetails || 0 >= financeModelSonDetails.size()) {
            log.info("导出指定项目的子任务列表，未找到符合要求的子任务。参数{}", query.toString());
            return new ArrayList<>();
        }
        financeModelSonDetails.stream().peek(s -> {
            s.setFillingRequirements(financeModelDetail.getFillingRequirements());
        }).collect(Collectors.toList());

        List<FinanceModelSonDetailPoiVo> financeModelSonDetailPoiVos = new ArrayList<>();
        for (FinanceModelSonDetail financeModelSonDetail : financeModelSonDetails) {
            FinanceModelSonDetailPoiVo financeModelSonDetailPoiVo = new FinanceModelSonDetailPoiVo();
            financeModelSonDetailPoiVo.setSn(financeModelSonDetail.getSn());
            financeModelSonDetailPoiVo.setManagerName(financeModelSonDetail.getManagerName());
            financeModelSonDetailPoiVo.setFillingRequirements(financeModelSonDetail.getFillingRequirements());
            financeModelSonDetailPoiVo.setActualTime(financeModelSonDetail.getActualTime());
            financeModelSonDetailPoiVo.setActualType(financeModelSonDetail.getActualType());
            financeModelSonDetailPoiVos.add(financeModelSonDetailPoiVo);
        }
        return financeModelSonDetailPoiVos;
    }

    @Override
    public Result<?> returnAndRewrite(String id, String msg) {
        FinanceModelSonDetail financeModelSonDetail = this.getById(id);
        if (null == financeModelSonDetail) {
            log.info("指定子任务退回重填未找到相关的子任务:{}", id);
            return Result.failed(ReturnCode.PARAM_ERROR);
        }
        if (1 == financeModelSonDetail.getActualStatus()) {
            log.info("指定子任务退回重填该子任务未完成不可重填！:{}", id);
            return Result.failed(ReturnCode.PARAM_ERROR.getCode(), "该子任务未完成，禁止重填！");
        }
        FinanceModelDetail financeModelDetail = financeModelDetailService.getById(financeModelSonDetail.getModelId());
        if (null == financeModelDetail) {
            log.error("指定子任务退回重填未找到子任务所属的项目:{}", id);
            return Result.failed(ReturnCode.PARAM_ERROR);
        }
        if (1 == financeModelDetail.getActiveClose()) {
            return Result.failed(ReturnCode.PARA_ERROR.getCode(), "该子任务所属的项目已关闭，该操作无效");
        }
        financeModelSonDetail.setActualStatus(1);
        Long newTime = System.currentTimeMillis();
        if (newTime > financeModelDetail.getTimeNodeNum()) {
            financeModelDetail.setActualStatus(2);
            financeModelDetail.setActualType(2);
            financeModelSonDetail.setActualType(2);
        } else {
            financeModelDetail.setActualStatus(4);
            financeModelDetail.setActualType(0);
            financeModelSonDetail.setActualType(4);
        }
        financeModelDetail.setActualTime("");
        financeModelSonDetail.setCommitText("");
        financeModelSonDetail.setActualTime("");
        this.updateById(financeModelSonDetail);
        financeModelDetailService.updateById(financeModelDetail);
        List<CompleteFile> completeFiles = completeFileService.list(new LambdaQueryWrapper<CompleteFile>()
                .eq(CompleteFile::getFinanceModelSonDetailId, id)
                .eq(CompleteFile::getFinanceModelDetailId, financeModelDetail.getId())
                .eq(CompleteFile::getIsDel, 0)
        );
        completeFiles.forEach(c -> c.setIsDel(1));
        completeFileService.updateBatchById(completeFiles);
        //通知
        String accessToken = baseService.getAccessToken();
        if (null == accessToken || 0 >= accessToken.length()) {
            log.error("指定子任务退回重填未获取到Token,无法发起通知:{}", id);
            return Result.failed(ReturnCode.ACCESS_TOKEN_ERROR);
        }
        String json = QwNoticeBodyUtils.returnAndRewriteBody(
                financeModelSonDetail.getManagerCode(),
                financeModelSonDetail.getSn(),
                msg,
                AgentId
        );
        FinanceTaskUtils.getPushNotice(accessToken, json, null);
        return Result.failed(ReturnCode.SUCCESS);
    }

    @Override
    public Result<?> delSonDetail(String id) {
        FinanceModelSonDetail financeModelSonDetail = this.getById(id);
        if (null == financeModelSonDetail) {
            log.error("删除子任务，参数:{},未找到该任务", id);
            return Result.failed(ReturnCode.SELECT_NULL_ERROR);
        }
        financeModelSonDetail.setIsDel(1);
        boolean flag = this.updateById(financeModelSonDetail);
        return flag ? Result.succeed(ReturnCode.SUCCESS) : Result.failed(ReturnCode.ERROR);
    }

    @Override
    public Result<?> delCommitFile(String id) {
        CompleteFile completeFile = completeFileService.getById(id);
        if (null == completeFile) {
            return Result.failed(ReturnCode.SELECT_NULL_ERROR.getCode(), "未找到对应的附件。");
        }
        completeFile.setIsDel(1);
        completeFileService.updateById(completeFile);
        return Result.succeed(ReturnCode.SUCCESS);
    }

    @Override
    public Result<?> proactivelyRemind(String id) {
        FinanceModelSonDetail financeModelSonDetail = this.getById(id);
        if (null == financeModelSonDetail) {
            log.error("主动提醒-企业微信，未找到该子任务。参数:{}", id);
            return Result.failed(ReturnCode.SELECT_NULL_ERROR);
        }
        String accessToken = baseService.getAccessToken();
        String body = QwNoticeBodyUtils.proactivelyRemind(financeModelSonDetail.getManagerCode(), AgentId, financeModelSonDetail.getSn());
        FinanceTaskUtils.getPushNotice(accessToken, body, null);
        return Result.succeed("完成");
    }

    @Override
    public Result<?> proactivelyRemindEmaill(String id) {
        FinanceModelSonDetail financeModelSonDetail = this.getById(id);
        if (null == financeModelSonDetail) {
            log.error("主动提醒-邮件提醒，未找到该子任务。参数:{}", id);
            return Result.failed(ReturnCode.SELECT_NULL_ERROR);
        }
        FinanceUser financeUser = financeUserService.getOneUser(financeModelSonDetail.getManagerCode());
        if (null == financeUser) {
            log.error("主动提醒-邮件提醒，未找到该用户信息。参数:{}", id);
            return Result.failed(ReturnCode.SELECT_NULL_ERROR);
        }
        if (null == financeUser.getUserEmail() && 0 < financeUser.getUserEmail().length()) {
            log.error("主动提醒-邮件提醒，未找到该用户邮箱信息。参数:{}", id);
            return Result.failed(ReturnCode.SELECT_NULL_ERROR);
        }
        EmailUtils.sendEmail(financeUser.getUserEmail(),
                "代办任务提醒",
                "你好，管理员主动提醒你查看当前任务，编号：" + financeModelSonDetail.getSn(),
                EmailUtils.getMailAccount());
        return Result.succeed("完成");
    }

    /**
     * 更新项目
     *
     * @param financeModelDetail 子任务数据体
     * @param type               灯状态
     */
    private void updateFinanceModelDetail(FinanceModelDetail financeModelDetail, Integer type) {
        switch (type) {
            case 0:
                financeModelDetail.setActualType(0);
                financeModelDetail.setActualStatus(0);
                financeModelDetail.setActualTime(DateUtil.format(new Date(), "dd日HH:mm"));
                break;
            case 1:
                financeModelDetail.setActualType(1);
                financeModelDetail.setActualStatus(1);
                financeModelDetail.setActualTime(DateUtil.format(new Date(), "MM月dd日HH:mm"));
                break;
            default:
                log.error("子任务提交完成-更新该项目整体状态-未找到对应状态-error错误");
                return;
        }
        financeModelDetailService.updateById(financeModelDetail);
        log.info("子任务提交完成,经判定该任务为当前项目最后一个完成任务，通知负责人提醒");
        //进行通知负责人查阅
        String accessToken = baseService.getAccessToken();
        String body = QwNoticeBodyUtils.completeModelDetail(financeModelDetail.getManagerCode(), AgentId, urlNotice,
                financeModelDetail.getModelName(), financeModelDetail.getLevel(), financeModelDetail.getTimeNode(), financeModelDetail.getSn());
        FinanceTaskUtils.getPushNotice(accessToken, body, null);
        log.info("子任务提交完成,经判定该任务为当前项目最后一个完成任务，更新该项目整体状态-结束");
    }

    /**
     * @param timeNode 节点时间戳
     * @return 返回的灯状态
     */
    private Integer completionTime(Long timeNode) {
        Date time = new Date();
        //当前时间
        Long millis = System.currentTimeMillis();
        if (timeNode < millis) {
            return 1;
        }
        return 0;
    }

    /**
     * 校验时间是否符合
     *
     * @param create  创建时间
     * @param current 当前时间
     * @return 状态
     */
    private boolean verifyExpiration(int create, int current) {
        if (create < current) {
            return true;
        }
        return false;
    }


    public static void main(String[] args) {
        System.out.println(DateUtil.month(new Date()));
    }
}
