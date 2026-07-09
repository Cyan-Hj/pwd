package com.delta.app;

import com.delta.common.config.JwtProperties;
import com.delta.common.config.SmsProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = "com.delta")
@EnableConfigurationProperties({JwtProperties.class, SmsProperties.class})
@EnableJpaRepositories(basePackages = "com.delta")
@EntityScan(basePackages = "com.delta")
public class


DeltaPlayApplication {

    public static void main(String[] args) {
        SpringApplication.run(DeltaPlayApplication.class, args);
    }
}
