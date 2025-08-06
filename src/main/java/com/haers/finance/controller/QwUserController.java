package com.haers.finance.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.haers.finance.constant.RedisConstant;
import com.haers.finance.entity.FinanceSysUser;
import com.haers.finance.enums.Result;
import com.haers.finance.enums.ReturnCode;
import com.haers.finance.mapper.FinanceSysPermsMapper;
import com.haers.finance.service.BaseService;
import com.haers.finance.service.FinanceSysUserService;
import com.haers.finance.utils.FinanceTaskUtils;
import com.haers.finance.utils.JwtUtil;
import com.haers.finance.utils.RedisUtils;
import com.haers.finance.utils.json.EntityJsonUtil;
import com.haers.finance.vo.LoginRole;
import com.haers.finance.vo.LoginUserVo;
import com.haers.finance.vo.QwLoginVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.beanutils.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.view.RedirectView;

import javax.annotation.Resource;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * @Description 企业微信Controller
 * @Author Zjt
 * @Date 2025/1/7 11:21
 */
@Slf4j
@Controller
public class QwUserController {
    @Value("${qywx.CorpID}")
    private String appId;
    @Value("${qywx.oAuthUrl}")
    private String redirectUri;
    @Value("${qywx.AgentId}")
    private String AgentId;
    private static final String CHARACTERS = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

    //企微授权
    @GetMapping("/qw/oauth")
    public ResponseEntity<Void> oauth() {
        log.info("企微授权--------start");
        StringBuffer sbUrl = new StringBuffer("https://open.weixin.qq.com/connect/oauth2/authorize?");
        sbUrl.append("appid=").append(appId);
        sbUrl.append("&redirect_uri=").append(urlEncode());
        sbUrl.append("&response_type=code&scope=snsapi_base");
        sbUrl.append("&agentid=").append(AgentId);
        sbUrl.append("&state=1");
        sbUrl.append("#wechat_redirect");
        log.info("企微授权--------url:{}", sbUrl);
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.LOCATION, sbUrl.toString());
        // 返回ResponseEntity对象，设置响应状态码为302
        return new ResponseEntity<>(headers, HttpStatus.FOUND);
    }


    /**
     * 生成指定长度的随机字符串
     *
     * @param length 字符串的长度
     * @return 生成的随机字符串
     */
    public String generateRandomString(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            int randomIndex = ThreadLocalRandom.current().nextInt(CHARACTERS.length());
            sb.append(CHARACTERS.charAt(randomIndex));
        }
        return sb.toString();
    }

    /**
     * @return url进行Encode编码
     */
    public String urlEncode() {
        try {
            return URLEncoder.encode(redirectUri, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            return null;
        }
    }

}
