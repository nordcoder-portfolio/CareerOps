package com.careerops;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@ConfigurationPropertiesScan
public class CareerOpsApplication {

    public static void main(String[] args) {
        SpringApplication.run(CareerOpsApplication.class, args);
    }
}
