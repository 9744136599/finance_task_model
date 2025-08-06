package com.haers.finance.utils;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.haers.finance.Exception.ParamIsNullException;
import com.haers.finance.enums.ReturnCode;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;



/**
 * @Description 分页查询实体Bean转换Vo
 * @Author YZY
 * @Date 2024/12/19 14:14
 */
@Slf4j
public class IpageConvert {

    /**
     * @param pageInfoPo pageInfoPo PageInfo<Po>对象</>
     * @param v          V类型
     * @param type       路径
     * @param <P>
     * @param <V>
     * @return 返回转换后的
     */
    public static <P, V> IPage<V> pageVoCovert(IPage<P> pageInfoPo, Class<V> v, String type) {
        // 创建Page对象，实际上是一个ArrayList类型的集合
        try {
            if (pageInfoPo != null) {
                IPage<V> page = new Page<>(pageInfoPo.getCurrent(), pageInfoPo.getSize());
                page.setTotal(pageInfoPo.getTotal());
                List<P> records = pageInfoPo.getRecords();
                List<V> list = new ArrayList<>();
                for (P record : records) {
                    if (record != null) {
                        V newV = v.newInstance();
                        // 把原对象数据拷贝到新的对象
                        BeanUtil.copyProperties(record, newV);
                        list.add(newV);
                    }
                }
                page.setRecords(list);
                page.setTotal(pageInfoPo.getTotal());
                return page;
            }
        } catch (Exception e) {
            log.error(String.format("{%s}方法转换VO失败", type), e);
            throw new ParamIsNullException(ReturnCode.PARAM_CON_ERROR.getCode(), ReturnCode.PARAM_CON_ERROR.getValue());
        }
        return null;
    }
}
