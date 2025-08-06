package com.haers.finance.config;

import lombok.extern.slf4j.Slf4j;
import org.dromara.x.file.storage.core.platform.FileStorageClientFactory;
import org.dromara.x.file.storage.core.platform.FtpFileStorageClientFactory;
import org.dromara.x.file.storage.spring.SpringFileStorageProperties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 自定义存储平台设置
 */
@Slf4j
@Component
public class CustomFileStorage {


    /**
     * 自定义存储平台的 Client 工厂类
     */
    @Bean
    @ConditionalOnClass(name = {"org.apache.commons.net.ftp.FTPClient", "cn.hutool.extra.ftp.Ftp"})
    public List<FileStorageClientFactory<?>> myFtpFileStorageClientFactory(SpringFileStorageProperties properties) {
        log.info("自定义 FTP 存储平台的 Client 工厂类");
        return properties.getFtp().stream()
                .filter(SpringFileStorageProperties.SpringFtpConfig::getEnableStorage)
                .map(FtpFileStorageClientFactory::new)
                .collect(Collectors.toList());
    }

    /**
     * 自定义存储平台的 Client 工厂类
     */
    @Bean
    @ConditionalOnClass(name = {"org.apache.commons.net.ftp.FTPClient", "cn.hutool.extra.ftp.Ftp"})
    public List<FileStorageClientFactory<?>> myFtpFileStorageClientFactory2(SpringFileStorageProperties properties) {
        log.info("自定义 FTP 存储平台的 Client 工厂类");
        return properties.getFtp().stream()
                .filter(SpringFileStorageProperties.SpringFtpConfig::getEnableStorage)
                .map(FtpFileStorageClientFactory::new)
                .collect(Collectors.toList());
    }

}
