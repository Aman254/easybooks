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
        return createScript("redis/scripts/issue-otp.lua");
    }

    @Bean("verifyOtpScript")
    public DefaultRedisScript<Long> verifyOtpScript() {
        return createScript("redis/scripts/verify-otp.lua");
    }

    @Bean("consumeRegistrationTokenScript")
    public DefaultRedisScript<Long> consumeRegistrationTokenScript() {
        return createScript(
                "redis/scripts/consume-registration-token.lua"
        );
    }

    private DefaultRedisScript<Long> createScript(String path) {

        ClassPathResource resource = new ClassPathResource(path);

        if (!resource.exists()) {
            throw new IllegalStateException(
                    "Redis Lua script not found: " + path
            );
        }

        DefaultRedisScript<Long> script =
                new DefaultRedisScript<>();

        script.setLocation(resource);
        script.setResultType(Long.class);

        return script;
    }
}