package com.bishe.emergency;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 鏍″洯搴旀€ョ墿璧勬櫤鑳界鐞嗙郴缁熻璁′笌瀹炵幇
 * 涓诲惎鍔ㄧ被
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
