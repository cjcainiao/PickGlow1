package com.pickglow;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@MapperScan("com.pickglow.mapper")
@EnableAspectJAutoProxy(exposeProxy = true)
@EnableAsync
public class pickglowApplication {
    public static void main(String[] args) {
        SpringApplication.run(pickglowApplication.class, args);
    }
}
