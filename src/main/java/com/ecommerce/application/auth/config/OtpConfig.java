package com.ecommerce.application.auth.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.script.DefaultRedisScript;

@Configuration
@EnableConfigurationProperties(OtpProperties.class)
public class OtpConfig {

    @Bean("issueOtpScript")
    public DefaultRedisScript<Long> issueOtpScript() {

        DefaultRedisScript<Long> script =
                new DefaultRedisScript<>();

        script.setLocation(
                new ClassPathResource(
                        "redis/scripts/issue-otp.lua"
                )
        );

        script.setResultType(Long.class);

        return script;
    }

    @Bean("verifyOtpScript")
    public DefaultRedisScript<Long> verifyOtpScript() {

        DefaultRedisScript<Long> script =
                new DefaultRedisScript<>();

        script.setLocation(
                new ClassPathResource(
                        "redis/scripts/verify-otp.lua"
                )
        );

        script.setResultType(Long.class);

        return script;
    }
}