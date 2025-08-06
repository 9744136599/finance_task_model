package com.haers.finance.task;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.haers.finance.constant.FinanceSystemConstant;
import com.haers.finance.entity.FinanceSysUser;
import com.haers.finance.entity.FinanceSysUserRole;
import com.haers.finance.entity.FinanceTaskLog;
import com.haers.finance.entity.FinanceUser;
import com.haers.finance.entity.view.EmployeeView;
import com.haers.finance.service.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.crypto.hash.SimpleHash;
import org.apache.shiro.util.ByteSource;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

import static com.haers.finance.shiro.TokenRealm.GLOBE_SALT;

/**
 * @Description 类功能简要描述
 * @Author Zjt
 * @Date 2025/1/9 13:27
 */
@Slf4j
@Component
@EnableScheduling
public class UserTask {
    @Resource
    private FinanceUserService financeUserService;
    @Resource
    private EmployeeViewService employeeViewService;
    @Resource
    private FinanceTaskLogService financeTaskLogService;
    @Resource
    private FinanceSysUserService financeSysUserService;
    @Resource
    private FinanceSysUserRoleService financeSysUserRoleService;

    /**
     * 每天早上1点20分0秒执行获取第二天需要执行的推送项目
     */
    @Scheduled(cron = "0 30 1 * * ? ")
    public void projectTask() {
        Map<String, Object> map = new HashMap<>();
        log.info("定时扫描同步集团员工架构----------开始");
        List<FinanceUser> financeUsers = financeUserService.list(
                new QueryWrapper<FinanceUser>()
                        .eq("is_del", 0)
        );
        List<EmployeeView> employeeViews = employeeViewService.getHrUserView();
        //财务系统用户code
        Set<String> financeUsersCode = financeUsers.stream()
                .map(FinanceUser::getWorkCode)
                .collect(Collectors.toSet());
        //hr系统code
        Set<String> employeeViewsCode = employeeViews.stream()
                .map(EmployeeView::getCode)
                .collect(Collectors.toSet());
        //计算本系统数据与HR数据是否有多出的部分，如有，则删
        List<FinanceUser> result = financeUsers.stream()
                .filter(bean -> !employeeViewsCode.contains(bean.getWorkCode()))
                .collect(Collectors.toList());
        if (0 < result.size()) {
            List<FinanceUser> collect = result.stream().peek(i -> i.setIsDel(1)).peek(i->i.setUpdateTime(new Date())).collect(Collectors.toList());
            financeUserService.updateBatchById(collect);
            map.put("isDelSize", result.size());
            isDelSysUser(collect);
        }
        //计算本系统数据与HR数据是否有缺少部分出的部分，如有，则加
        List<EmployeeView> employeeViewNew = employeeViews.stream()
                .filter(bean -> !financeUsersCode.contains(bean.getCode()))
                .collect(Collectors.toList());
        if (0 < employeeViewNew.size()) {
            List<FinanceUser> financeUsersNew = getConvertUser(employeeViewNew);
            financeUserService.saveBatch(financeUsersNew);
            createSysUser(financeUsersNew);
            map.put("newSize", financeUsersNew.size());
        }
        log.info("定时扫描同步集团员工架构-结束");
        financeTaskLogService.save(new FinanceTaskLog(
                9,
                "定时扫描同步集团员工架构",
                "正常结束", JSONUtil.toJsonStr(map.toString())
        ));
    }


    /**
     * 创建账号
     *
     * @param financeUsersNew
     */
    private void createSysUser(List<FinanceUser> financeUsersNew) {
        List<String> workList = financeUsersNew.stream().map(i -> i.getWorkCode()).collect(Collectors.toList());
        log.info("定时任务开始创建账号，工号集合{}", workList.toString());
        List<FinanceSysUser> financeSysUsers = new ArrayList<>();
        for (FinanceUser f : financeUsersNew) {
            String shaPwd = new SimpleHash("SHA-256",
                    "Haers" + f.getWorkCode(),
                    ByteSource.Util.bytes(GLOBE_SALT),
                    1024).toHex();
            FinanceSysUser financeSysUser = new FinanceSysUser(f.getWorkCode(), shaPwd, f.getWorkName(), f.getPositionName(), f.getWorkCode());
            financeSysUsers.add(financeSysUser);
        }
        financeSysUserService.saveBatch(financeSysUsers);
//        finance_sys_user_role
        List<FinanceSysUserRole> financeSysUserRoles = new ArrayList<>();
        for (FinanceSysUser f : financeSysUsers) {
            FinanceSysUserRole financeSysUserRole = new FinanceSysUserRole(f.getId(), Long.decode(FinanceSystemConstant.USER), f.getWorkCoke());
            financeSysUserRoles.add(financeSysUserRole);
        }
        financeSysUserRoleService.saveBatch(financeSysUserRoles);

    }

    /**
     * 注销账号
     *
     * @param result
     */
    private void isDelSysUser(List<FinanceUser> result) {
        List<String> workList = result.stream().map(i -> i.getWorkCode()).collect(Collectors.toList());
        log.info("定时任务开始注销账号，工号集合{}", workList.toString());
        List<FinanceSysUser> financeSysUsers = financeSysUserService.list(
                new QueryWrapper<FinanceSysUser>()
                        .in("work_coke", workList)
        );
        List<FinanceSysUser> collect = financeSysUsers.stream().peek(i -> i.setIsDel(1)).collect(Collectors.toList());
        financeSysUserService.updateBatchById(collect);
    }


    /**
     * hr视图获取员工数据转换为财务系统数据结构
     *
     * @param employeeViews HR视图数据体
     * @return 财务系统数据体
     */
    private List<FinanceUser> getConvertUser(List<EmployeeView> employeeViews) {
        return employeeViews.stream().map(i -> new FinanceUser(i.getCode(), i.getName(), i.getDepartmentCode(), i.getPosition(), i.getPhone(), i.getSex(), i.getEmail())).collect(Collectors.toList());
    }
}
