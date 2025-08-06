package com.haers.finance.service.impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.haers.finance.entity.FinanceCompany;
import com.haers.finance.entity.FinanceDepartment;
import com.haers.finance.entity.FinanceUser;
import com.haers.finance.entity.view.EmployeeView;
import com.haers.finance.enums.Result;
import com.haers.finance.enums.ReturnCode;
import com.haers.finance.mapper.FinanceCompanyMapper;
import com.haers.finance.mapper.FinanceUserMapper;
import com.haers.finance.service.EmployeeViewService;
import com.haers.finance.service.FinanceCompanyService;
import com.haers.finance.service.FinanceDepartmentService;
import com.haers.finance.service.FinanceUserService;
import com.haers.finance.utils.RedisUtils;
import com.haers.finance.utils.json.EntityJsonUtil;
import com.haers.finance.vo.FinanceUserCascade;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
public class FinanceUserServiceImpl extends ServiceImpl<FinanceUserMapper, FinanceUser> implements FinanceUserService {
    @Value("${key.redis.userQuery}")
    private String userQuery;

    @Resource
    private EmployeeViewService employeeViewService;
    @Resource
    private FinanceCompanyMapper financeCompanyMapper;
    @Resource
    private FinanceUserService financeUserService;
    @Resource
    private FinanceDepartmentService financeDepartmentService;
    @Resource
    private FinanceCompanyService financeCompanyService;
    @Resource
    private RedisUtils redisUtils;

    @Override
    public Result<?> hrUserPulling() {
        List<EmployeeView> employeeViews = employeeViewService.getHrUserView();
        if (null == employeeViews || 0 >= employeeViews.size()) {
            return Result.failed(ReturnCode.HR_GET_USER_NULL);
        }
        List<FinanceUser> financeUsers = getConvertUser(employeeViews);
        this.saveBatch(financeUsers);
        log.info("从HR视图拉取员工----------end，执行状态码{}", ReturnCode.SUCCESS.getCode());
        return Result.succeed("主动拉取员工完成！");
    }

    @Override
    public Result<?> subOrdinateQuery() {
        List<FinanceUserCascade> rootNodes = new ArrayList<>();
        List<FinanceUserCascade> nodes = new ArrayList<>();
        if (redisUtils.hasKey(userQuery)) {
            log.info("部门人员级联内容获取------读取缓存");
            String json = (String) redisUtils.get(userQuery);
            rootNodes = EntityJsonUtil.entityListJson(json, FinanceUserCascade.class);
        } else {
            rootNodes = getUserQueryList();
        }
        for (FinanceUserCascade f : rootNodes) {
            if (null != f.getChildren() && 0 < f.getChildren().size()) {
                nodes.add(f);
            }
        }
        log.info("部门人员级联内容获取结束");
        return Result.succeed(nodes);
    }

    @Override
    public FinanceUser getOneUser(String workCode) {
        return financeUserService.getOne(new QueryWrapper<FinanceUser>()
                .eq("work_code",workCode)
                .eq("is_del",0)
        );
    }

    /**
     * 获取人员级联数据，当redis中没有的时候重新获取
     *
     * @return 级联数据
     */
    private List<FinanceUserCascade> getUserQueryList() {
        log.info("部门人员级联内容获取------缓存失效重新获取");
        List<FinanceUserCascade> rootNodes = new ArrayList<>();
        List<FinanceUser> financeUserList = financeUserService.list(
                new QueryWrapper<FinanceUser>().eq("is_del",0)
        );
        List<FinanceCompany> financeCompanies = financeCompanyService.list(
                new QueryWrapper<FinanceCompany>().eq("is_del",0)
        );
        List<FinanceDepartment> financeDepartments = financeDepartmentService.list(
                new QueryWrapper<FinanceDepartment>().eq("is_del",0)
        );
        List<FinanceUserCascade> financeUser = new ArrayList<>();

        for (FinanceCompany f : financeCompanies) {
            financeUser.add(new FinanceUserCascade(f.getCompanyCode(), f.getCompanyName(), null));
        }
        for (FinanceDepartment f : financeDepartments) {
            if (null != f.getDepartmentParentCode() && 0 < f.getDepartmentParentCode().length()) {
                financeUser.add(new FinanceUserCascade(f.getDepartmentCode(), f.getDepartmentName(), f.getDepartmentParentCode()));
            } else {
                financeUser.add(new FinanceUserCascade(f.getDepartmentCode(), f.getDepartmentName(), f.getCompanyCode()));
            }
        }
        for (FinanceUser f : financeUserList) {
            financeUser.add(new FinanceUserCascade(f.getWorkCode(), f.getWorkName(), f.getDepartmentCode()));
        }
        Map<String, FinanceUserCascade> nodeMap = new HashMap<>();
        for (FinanceUserCascade f : financeUser) {
            nodeMap.put(f.getValue(), f);
        }
        for (FinanceUserCascade node : financeUser) {
            String parentId = node.getParentCode();
            if (parentId == null || !nodeMap.containsKey(parentId)) {
                // 如果没有父ID或父节点不存在于列表中（可能是根节点），则将其添加到根节点列表
                rootNodes.add(node);
            } else {
                // 否则，将其添加到父节点的子节点列表中
                FinanceUserCascade parentNode = nodeMap.get(parentId);
                parentNode.addChild(node);
            }
        }
        List<FinanceUserCascade> result = new ArrayList<>();
        for (FinanceUserCascade rootNode : rootNodes) {
            if (!rootNode.getChildren().isEmpty()) {
                // 删除子集
                removeEmptyChildren(rootNode);
                // 删除父级
                removeEmptyChildren(rootNode);
                result.add(rootNode);
            }
        }
        redisUtils.set(userQuery, JSONUtil.toJsonStr(result), 86400);
        log.info("部门人员级联内容获取------缓存已更新。");
        return result;
    }

    private void removeEmptyChildren(FinanceUserCascade rootNode) {
        for (int i = 0; i < rootNode.getChildren().size(); i++) {
            FinanceUserCascade financeUserCascade = rootNode.getChildren().get(i);
            if (!isNumber(financeUserCascade.getValue())) {
                if (financeUserCascade.getChildren() == null || 0 == financeUserCascade.getChildren().size()){
                    rootNode.getChildren().remove(financeUserCascade);
                    removeEmptyChildren(rootNode);
                } else {
                    removeEmptyChildren(financeUserCascade);
                }
            }
        }
    }

    private boolean isNumber(String str) {
        try {
            Integer.parseInt(str);
            return true;
        } catch(Exception e){
            return false;
        }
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
