package com.bishe.emergency;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 校园应急物资智能管理系统设计与实现
 * 主启动类
 */
@SpringBootApplication
@MapperScan("com.bishe.emergency.mapper")
@EnableAsync
@EnableScheduling
public class EmergencyApplication {

    public static void main(String[] args) {
        SpringApplication.run(EmergencyApplication.class, args);
    }
}
