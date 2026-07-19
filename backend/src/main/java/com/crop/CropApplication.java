package com.crop;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.crop.mapper")
public class CropApplication {
    public static void main(String[] args) {
        SpringApplication.run(CropApplication.class, args);
    }
}
