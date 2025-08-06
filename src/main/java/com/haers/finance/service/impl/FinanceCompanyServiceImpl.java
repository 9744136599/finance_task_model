package com.haers.finance.service.impl;

import com.haers.finance.entity.FinanceCompany;
import com.haers.finance.entity.FinanceDepartment;
import com.haers.finance.entity.view.CorporationView;
import com.haers.finance.entity.view.DepartmentView;
import com.haers.finance.enums.Result;
import com.haers.finance.enums.ReturnCode;
import com.haers.finance.mapper.FinanceCompanyMapper;
import com.haers.finance.service.CorporationViewService;
import com.haers.finance.service.DepartmentViewService;
import com.haers.finance.service.FinanceCompanyService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.haers.finance.utils.FinanceTaskUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author Zero
 * @since 2024年12月16日
 */
@Slf4j
@Service
public class FinanceCompanyServiceImpl extends ServiceImpl<FinanceCompanyMapper, FinanceCompany> implements FinanceCompanyService {

    @Autowired
    private CorporationViewService corporationViewService;

    @Override
    public Result<?> hrCompany() {
        List<CorporationView> corporationViews = corporationViewService.getHrCompanyView();
        List<FinanceCompany> companines = FinanceTaskUtils.getConvertCorporation(corporationViews);
        this.saveBatch(companines);
        log.info("从HR视图拉取公司----------end，执行状态码{}", ReturnCode.SUCCESS.getCode());
        return Result.succeed("主动拉取部门完成！");
    }


}
