package com.careerguide;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.careerguide.mapper")
public class CareerGuideApplication {

    public static void main(String[] args) {
        SpringApplication.run(CareerGuideApplication.class, args);
    }
}
