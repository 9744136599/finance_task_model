package com.haers.finance.service.impl;

import com.haers.finance.entity.FinanceModelSon;
import com.haers.finance.mapper.FinanceModelSonMapper;
import com.haers.finance.service.FinanceModelSonService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author Zero
 * @since 2024年12月11日
 */
@Service
public class FinanceModelSonServiceImpl extends ServiceImpl<FinanceModelSonMapper, FinanceModelSon> implements FinanceModelSonService {

    @Override
    public void isDel() {
        this.getBaseMapper().isDel();
    }
}
