package com.example.xupt;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 应用程序入口类
 */
@SpringBootApplication
@MapperScan("com.example.xupt.mapper")
@EnableScheduling  // 启用定时任务支持
public class XuptApplication {

    public static void main(String[] args) {
        SpringApplication.run(XuptApplication.class, args);
    }

}
