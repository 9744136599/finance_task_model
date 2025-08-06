package com.haers.finance.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.haers.finance.constant.FinanceSystemConstant;
import com.haers.finance.entity.FinanceModel;
import com.haers.finance.entity.FinanceModelDetail;
import com.haers.finance.entity.FinanceModelSonDetail;
import com.haers.finance.entity.FinanceUser;
import com.haers.finance.enums.*;
import com.haers.finance.mapper.FinanceModelDetailMapper;
import com.haers.finance.mapper.FinanceModelSonDetailMapper;
import com.haers.finance.mapper.FinanceUserMapper;
import com.haers.finance.service.BaseService;
import com.haers.finance.service.FinanceModelDetailService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.haers.finance.service.FinanceModelFileService;
import com.haers.finance.service.FinanceModelSonDetailService;
import com.haers.finance.utils.FinanceTaskUtils;
import com.haers.finance.utils.IpageConvert;
import com.haers.finance.utils.QwNoticeBodyUtils;
import com.haers.finance.vo.FinanceModelDetailContentVo;
import com.haers.finance.vo.FinanceModelDetailPageVO;
import com.haers.finance.vo.ProjectScheduleVo;
import com.haers.finance.vo.SummaryModelDetail;
import lombok.extern.slf4j.Slf4j;
import okhttp3.internal.http2.ErrorCode;
import org.apache.commons.beanutils.ConvertUtils;
import org.apache.velocity.runtime.directive.contrib.For;
import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Pattern;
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
public class FinanceModelDetailServiceImpl extends ServiceImpl<FinanceModelDetailMapper, FinanceModelDetail> implements FinanceModelDetailService {
    @Value("${qywx.AgentId}")
    private String agentId;
    @Resource
    private FinanceModelDetailMapper financeModelDetailMapper;

    @Resource
    private FinanceModelSonDetailMapper financeModelSonDetailMapper;

    @Resource
    private FinanceUserMapper financeUserMapper;
    @Resource
    private BaseService baseService;
    @Resource
    private FinanceModelSonDetailService financeModelSonDetailService;
    @Resource
    private FinanceModelFileService financeModelFileService;

    /**
     * 分页获取项目中心列表
     *
     * @param query
     * @return
     * @author yzy
     */
    @Override
    public Result<?> selectModelPage(Query query) {
        log.info("分页获取模块化表格列表开始执行-");
        String[] executeNames = null;
        String[] managerNames = null;
        if (null != query.getManagerName() && 0 < query.getManagerName().length()) {
            managerNames = query.getManagerName().split(",");
        }
        if (null != query.getExecuteName() && 0 < query.getExecuteName().length) {
            executeNames = query.getExecuteName();
        }
        if (null != query.getActualStatus() && "5".equals(query.getActualStatus())) {
            query.setActualStatus(null);
            query.setActualClose("1");
        }
//        建立查询
        Page<FinanceModelDetail> page = new Page<>(query.getOffset(), query.getPageSize());
        Page<FinanceModelDetail> resultPage = financeModelDetailMapper.selectFinanceModelDetailsPage(
                page,
                query,
                managerNames,
                executeNames
        );


        // 获取查询结果记录列表
        List<FinanceModelDetail> records = resultPage.getRecords();
        // 更新Page对象中的记录列表
        resultPage.setRecords(records);
        IPage<FinanceModelDetailPageVO> financeModelDetailPageVOIPage = pageVoCovert(resultPage, FinanceModelDetailPageVO.class, "分页获取模块化表格");
        List<FinanceModelDetailPageVO> recordsPage = financeModelDetailPageVOIPage.getRecords();
        recordsPage = recordsPage.stream().peek(fiVO -> {
            fiVO.setActualStatusStr(
                    fiVO.getActualStatus() == 0 ? "已按期完成" :
                            fiVO.getActualStatus() == 1 ? "逾期已完成" :
                                    fiVO.getActualStatus() == 2 ? "逾期未完成" :
                                            "正常进行中");
        }).collect(Collectors.toList());
        financeModelDetailPageVOIPage.setRecords(recordsPage);

        // 使用BasePage进行封装并返回成功结果
        return Result.succeed(BasePage.init(financeModelDetailPageVOIPage));
    }

    /**
     * 查看是否为工号
     *
     * @param element
     * @return
     */
    private boolean isWorkCode(String element) {
        return Pattern.matches("^\\d{7}$", element);
    }

    /**
     * 查询指定项目子任务
     *
     * @param query
     * @return
     * @author yzy
     */
    @Override
    public Result<?> selectDetailAndSon(Query query) {
        // 创建主任务查询条件,确认主表(FinanceModelDetail)该模块是否存在
        FinanceModelDetail financeModelDetail = financeModelDetailMapper.selectOne(
                new QueryWrapper<FinanceModelDetail>()
                        .eq("id", query.getId())
        );
        // 未查询到主任务，则返回
        if (null == financeModelDetail) {
            log.info("未找到{}对应的主任务", query);
            return Result.failed(ReturnCode.SELECT_NULL_ERROR);
        }
        // 获取主任务的上报模板
        String fillingRequirements = financeModelDetail.getFillingRequirements();

        // 查询子任务，FinanceModelSonDetail中查询
        QueryWrapper<FinanceModelSonDetail> msdWrapper = Wrappers.query();
        QueryWrapper<FinanceModelSonDetail> select1 = msdWrapper.eq("model_id", query.getId())
                .select("model_id", "id", "sn", "manager_name", "manager_code", "actual_type", "actual_status", "actual_time");


        if ((null != query.getEndTime() && 0 < query.getEndTime().length()) && (null != query.getStartTime() && 0 < query.getStartTime().length())) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            // 拼接开始时间
            LocalDateTime startDateTime = LocalDateTime.parse(query.getStartTime() + " 00:00:00", formatter);
            // 拼接结束时间
            LocalDateTime endDateTime = LocalDateTime.parse(query.getEndTime() + " 23:59:59", formatter);
            select1.ge("create_time", startDateTime);
            // 设置小于等于结束时间
            select1.le("create_time", endDateTime);
        }
        if (null != query.getExecuteNames() && 0 < query.getExecuteNames().length()) {
            select1.in("manager_code", query.getExecuteNames().split(","));
        }

        List<FinanceModelSonDetail> financeModelSonDetails = financeModelSonDetailMapper.selectList(select1);
        if (null == financeModelSonDetails || 0 == financeModelSonDetails.size()) {
            log.info("未找到{}对应的子任务列表", query.toString());
            return Result.succeed(financeModelSonDetails);
        }
        financeModelSonDetails.stream().peek(s -> {
            s.setFillingRequirements(fillingRequirements);
            s.setUploadRequirements(financeModelDetail.getUploadRequirements());
        }).collect(Collectors.toList());
        return Result.succeed(financeModelSonDetails);
    }

    /**
     * 关闭制定项目子任务
     *
     * @param id
     * @return
     */
    @Override
    public Result<?> checkSonComplete(String id) {
        FinanceModelDetail financeModelDetail = financeModelDetailMapper.selectOne(
                new QueryWrapper<FinanceModelDetail>()
                        .eq("id", id)
        );
        // 未查询到主任务，则返回
        if (null == financeModelDetail) {
            log.info("未找到{}对应的主任务", id);
            return Result.failed(ReturnCode.SELECT_NULL_ERROR);
        }

        // 查找主任务的子任务列表
        QueryWrapper<FinanceModelSonDetail> msdWrapper = Wrappers.query();
        QueryWrapper<FinanceModelSonDetail> select1 = msdWrapper.eq("model_id", id);
        List<FinanceModelSonDetail> financeModelSonDetails = financeModelSonDetailMapper.selectList(select1);
        if (null == financeModelSonDetails || 0 == financeModelSonDetails.size()) {
            log.info("未找到{}对应的子任务列表", id);
            return Result.failed(ReturnCode.SELECT_NULL_ERROR);
        }
        for (int i = 0; i < financeModelSonDetails.size(); i++) {
            // 0完成，1未完成
            if (financeModelSonDetails.get(i).getActualStatus() == 1) {
                log.info("当前任务有未完成的子任务");
                return Result.failed(ReturnCode.REQUEST_COMPLETE_INVALID);
            }
        }
        financeModelDetail.setUpdateTime(new Date());
        financeModelDetail.setActiveClose(1);
        UpdateWrapper<FinanceModelDetail> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", id);
        int updateResult = financeModelDetailMapper.update(financeModelDetail, updateWrapper);
        if (updateResult > 0) {
            log.info("{}项目已成功关闭，结束。", id);
            return Result.succeed(String.format("编号%s该项目已成功关闭!", financeModelDetail.getSn()));
        } else {
            log.info("更新操作失败");
            return Result.failed(ReturnCode.REQUEST_UPDATE_INVALID);
        }
    }

    @Override
    public Result<?> viewCheckModelDetail(String id) {
        FinanceModelDetail financeModelDetail = this.getById(id);
        if (null == financeModelDetail) {
            log.info("查看指定项目内容，参数{},未找到指定项目", id);
            return Result.failed(ReturnCode.PARAM_ERROR);
        }
        ModelMapper modelMapper = new ModelMapper();
        modelMapper.getConfiguration().setMatchingStrategy(MatchingStrategies.STRICT);
        FinanceModelDetailContentVo financeModelDetailContentVo = modelMapper.map(financeModelDetail, FinanceModelDetailContentVo.class);
        return Result.succeed(financeModelDetailContentVo);
    }

    @Override
    public Result<?> completeModelDetail(String id) {
        FinanceModelDetail financeModelDetail = financeModelDetailMapper.selectOne(
                new QueryWrapper<FinanceModelDetail>()
                        .eq("id", id)
        );
        // 未查询到主任务，则返回
        if (null == financeModelDetail) {
            log.info("未找到{}对应的主任务", id);
            return Result.failed(ReturnCode.SELECT_NULL_ERROR);
        }

        // 查找主任务的子任务列表
        QueryWrapper<FinanceModelSonDetail> msdWrapper = Wrappers.query();
        QueryWrapper<FinanceModelSonDetail> select1 = msdWrapper.eq("model_id", id);
        List<FinanceModelSonDetail> financeModelSonDetails = financeModelSonDetailMapper.selectList(select1);
        if (null == financeModelSonDetails || 0 == financeModelSonDetails.size()) {
            log.info("未找到{}对应的子任务列表", id);
            return Result.failed(ReturnCode.SELECT_NULL_ERROR);
        }
        for (int i = 0; i < financeModelSonDetails.size(); i++) {
            // 0完成，1未完成
            if (financeModelSonDetails.get(i).getActualStatus() == 1) {
                log.info("当前任务有未完成的子任务");
                return Result.failed(ReturnCode.REQUEST_COMPLETE_INVALID);
            }
        }
        financeModelDetail.setUpdateTime(new Date());
        financeModelDetail.setActualStatus(5);
        UpdateWrapper<FinanceModelDetail> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", id);
        int updateResult = financeModelDetailMapper.update(financeModelDetail, updateWrapper);
        if (updateResult > 0) {
            log.info("{}项目已成功关闭，结束。", id);
            return Result.succeed(String.format("编号%s该项目已成功关闭!", financeModelDetail.getSn()));
        } else {
            log.info("更新操作失败");
            return Result.failed(ReturnCode.REQUEST_UPDATE_INVALID);
        }
    }

    @Override
    public Result<?> delModelDetail(String id) {
        FinanceModelDetail financeModelDetail = this.getById(id);
        if (null == financeModelDetail) {
            log.error("删除指定项目,未找到该项目:{}", id);
            return Result.failed(ReturnCode.SELECT_NULL_ERROR);
        }
        List<FinanceModelSonDetail> financeModelSonDetails = financeModelSonDetailMapper.selectList(
                new QueryWrapper<FinanceModelSonDetail>()
                        .eq("model_id", id)
                        .eq("is_del", 0)
        );
        List<String> userCodes = financeModelSonDetails.
                stream().map(FinanceModelSonDetail::getManagerCode)
                .collect(Collectors.toList());

        String accessToken = baseService.getAccessToken();
        userCodes.add(financeModelDetail.getManagerCode());
        String body = QwNoticeBodyUtils.delNoticeModelBody(userCodes, agentId, financeModelDetail.getModelName());
        FinanceTaskUtils.getPushNotice(accessToken, body, null);
        financeModelDetail.setIsDel(1);
        financeModelSonDetails.stream().forEach(f -> f.setIsDel(1));
        this.updateById(financeModelDetail);
        financeModelSonDetailService.updateBatchById(financeModelSonDetails);
        return Result.succeed(ReturnCode.SUCCESS);
    }

    @Override
    public Result<?> getFileList(String id) {
        FinanceModelDetail financeModelDetail = this.getById(id);
        if (null==financeModelDetail){
            return Result.succeed(null);
        }
        return financeModelFileService.getFileList(String.valueOf(financeModelDetail.getFinanceModeId()));
    }
}
