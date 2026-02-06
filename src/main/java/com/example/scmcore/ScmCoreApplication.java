package com.example.scmcore;

import org.mybatis.spring.annotation.MapperScan;  // 👈 이것도 추가!
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.example.scmcore.mapper")
public class ScmCoreApplication {
    public static void main(String[] args) {
        SpringApplication.run(ScmCoreApplication.class, args);
    }
}