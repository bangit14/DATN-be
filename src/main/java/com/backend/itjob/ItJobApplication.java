package com.backend.itjob;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FullyQualifiedAnnotationBeanNameGenerator;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableAsync
@EnableScheduling
@ComponentScan(
        basePackages = "com.backend.itjob",
        nameGenerator = FullyQualifiedAnnotationBeanNameGenerator.class
)
@MapperScan(
        basePackages = {
                "com.backend.itjob.auth.mapper.db",
                "com.backend.itjob.profile.mapper.db",
                "com.backend.itjob.cv.mapper.db",
                "com.backend.itjob.matching.mapper.db",
                "com.backend.itjob.job.mapper.db",
                "com.backend.itjob.application.mapper.db",
                "com.backend.itjob.common.notification.mapper.db"
        },
        nameGenerator = FullyQualifiedAnnotationBeanNameGenerator.class
)
@EnableFeignClients(basePackages = "com.backend.itjob.common.client")
public class ItJobApplication {

    public static void main(String[] args) {
        SpringApplication.run(ItJobApplication.class, args);
    }
}
