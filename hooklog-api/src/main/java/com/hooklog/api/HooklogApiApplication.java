package com.hooklog.api;

import com.hooklog.api.config.HooklogProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@EnableConfigurationProperties(HooklogProperties.class)
public class HooklogApiApplication {
    public static void main(String[] args) {
        SpringApplication.run(HooklogApiApplication.class, args);
    }
}
