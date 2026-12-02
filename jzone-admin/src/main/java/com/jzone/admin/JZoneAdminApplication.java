package com.jzone.admin;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@MapperScan("com.jzone.**.mapper")
@SpringBootApplication(scanBasePackages = "com.jzone")
public class JZoneAdminApplication {

    public static void main(String[] args) {
        SpringApplication.run(JZoneAdminApplication.class, args);
    }
}
