package com.haers.finance;

import cn.hutool.core.date.DateUtil;
import lombok.extern.slf4j.Slf4j;
import org.dromara.x.file.storage.spring.EnableFileStorage;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;

@Slf4j
@EnableFileStorage
@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class})
public class FinanceTaskModelApplication {

    public static void main(String[] args) {
        SpringApplication.run(FinanceTaskModelApplication.class, args);
        log.info("财务定时系统启动完成{}", DateUtil.date());
    }

}
