package com.example.graduationclean;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.example.graduationclean.mapper")
public class GraduationCleanApplication {
    public static void main(String[] args) {
        SpringApplication.run(GraduationCleanApplication.class, args);
    }
}