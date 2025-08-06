package com.haers.finance.utils.json;

import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;

import java.lang.reflect.Type;
import java.util.List;

/**
 * @Description JSON转实体类通用方法
 * 基于Hutool工具
 * @Author Zjt
 * @Date 2024/11/28 15:17
 */

public class EntityJsonUtil {
    public static <T> T entityJson(String json, Type type) {
        return new JSONObject(json).toBean(type);
    }

    public static <T> List<T> entityListJson(String json, Class<T> beanClass) {
        // 将JSON数组字符串转换为JSONArray对象
        JSONArray jsonArray = JSONUtil.parseArray(json);
        // 将JSONArray对象转换为List集合（包含Bean对象）
        return jsonArray.toList(beanClass);
    }
}
