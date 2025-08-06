package com.haers.finance.service;

import com.haers.finance.entity.view.CorporationView;
import com.baomidou.mybatisplus.extension.service.IService;
import com.haers.finance.entity.view.DepartmentView;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author Zero
 * @since 2024年12月16日
 */
public interface CorporationViewService extends IService<CorporationView> {

    List<CorporationView> getHrCompanyView();
}
