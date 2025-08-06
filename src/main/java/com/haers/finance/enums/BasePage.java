package com.haers.finance.enums;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.haers.finance.vo.FinanceUserVo;
import lombok.Data;

import java.util.List;

/**
 * @author
 * @date 2023/6/20$ 16:32$
 * @description
 * @see
 * @since
 */
@Data
public class BasePage<T> {
    /**
     * 每页显示的条数
     */
    private Integer pageSize = 10;

    /**
     * 当前的页码
     */
    private Integer current;

    /**
     * 一共有多少条记录
     */
    private Long total;

    /**
     * 一共有多少页
     */
    private Integer pages;

    /**
     * 每一页所显示的数据
     */
    private List<T> result;

    /**
     * 将MyBatisPlus返回的IPage数据封装为自定义
     */
    public static <T> BasePage<T> init(IPage<T> page) {
        BasePage<T> basePage = new BasePage<>();
        basePage.setCurrent(Long.valueOf(page.getCurrent()).intValue());
        basePage.setPages(Long.valueOf(page.getPages()).intValue());
        basePage.setTotal(page.getTotal());
        basePage.setResult(page.getRecords());
        basePage.setPageSize(Integer.valueOf(String.valueOf(page.getSize())));
        return basePage;

    }

    /**
     * 创建basePage对象返回
     *
     * @param list     值
     * @param num      总数
     * @param pageSize 页大小
     * @param offset   页数
     * @return basePage对象
     */
    public static <T> BasePage<T> createBasePage(List<T> list, Integer num, Integer pageSize, Integer offset) {
        BasePage<T> basePage = new BasePage<>();
        basePage.setCurrent(offset);
        basePage.setPages((num + pageSize - 1) / pageSize);
        basePage.setTotal(Long.valueOf(num));
        basePage.setResult(list);
        basePage.setPageSize(pageSize);
        return basePage;

    }

}
