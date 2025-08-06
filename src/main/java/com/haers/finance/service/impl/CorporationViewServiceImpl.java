package com.haers.finance.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.haers.finance.entity.view.CorporationView;
import com.haers.finance.entity.view.DepartmentView;
import com.haers.finance.mapper.CorporationViewMapper;
//import com.haers.finance.service.CorporationViewService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.haers.finance.service.CorporationViewService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author Zero
 * @since 2024年12月16日
 */
@DS("hr")
@Service
public class CorporationViewServiceImpl extends ServiceImpl<CorporationViewMapper, CorporationView> implements CorporationViewService {

    @Override
    public List<CorporationView> getHrCompanyView() {
        return this.list(new QueryWrapper<CorporationView>()
                .eq("是否生效",1));
    }
}
