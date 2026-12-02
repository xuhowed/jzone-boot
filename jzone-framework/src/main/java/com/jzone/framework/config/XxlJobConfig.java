package com.jzone.framework.config;

import com.xxl.job.core.executor.impl.XxlJobSpringExecutor;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "xxl.job")
public class XxlJobConfig {

    private String adminAddresses;
    private String accessToken;
    private Admin admin = new Admin();
    private Executor executor = new Executor();

    @Bean
    public XxlJobSpringExecutor xxlJobExecutor() {
        XxlJobSpringExecutor executor = new XxlJobSpringExecutor();
        executor.setAdminAddresses(admin.getAddresses());
        executor.setAccessToken(accessToken);
        executor.setAppname(this.executor.getAppname());
        executor.setAddress(this.executor.getAddress());
        executor.setIp(this.executor.getIp());
        executor.setPort(this.executor.getPort());
        executor.setLogPath(this.executor.getLogPath());
        executor.setLogRetentionDays(this.executor.getLogRetentionDays());
        return executor;
    }

    @Data
    public static class Admin {
        private String addresses;
    }

    @Data
    public static class Executor {
        private String appname;
        private String address;
        private String ip;
        private int port;
        private String logPath;
        private int logRetentionDays;
    }
}
