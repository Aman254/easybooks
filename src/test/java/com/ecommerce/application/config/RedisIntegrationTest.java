package com.ecommerce.application.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.test.context.ActiveProfiles;

import java.time.Duration;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class RedisIntegrationTest {

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Test
    void shouldStoreAndRetrieveValue() {

        String key = "easybooks:test:" + UUID.randomUUID();
        String value = "Hello Redis";

        try {
            redisTemplate.opsForValue()
                    .set(key, value, Duration.ofMinutes(1));

            String retrievedValue = redisTemplate
                    .opsForValue()
                    .get(key);

            assertThat(retrievedValue).isEqualTo(value);

        } finally {
            redisTemplate.delete(key);
        }
    }

    @Test
    void shouldStoreValueWithExpiration() {

        String key = "easybooks:test:ttl:" + UUID.randomUUID();

        try {
            redisTemplate.opsForValue()
                    .set(key, "temporary-value", Duration.ofSeconds(60));

            Long ttl = redisTemplate.getExpire(key);

            assertThat(ttl)
                    .isNotNull()
                    .isPositive()
                    .isLessThanOrEqualTo(60L);

        } finally {
            redisTemplate.delete(key);
        }
    }

    @Test
    void shouldIncrementCounter() {

        String key = "easybooks:test:counter:" + UUID.randomUUID();

        try {
            redisTemplate.opsForValue()
                    .set(key, "0", Duration.ofMinutes(1));

            Long firstAttempt = redisTemplate.opsForValue()
                    .increment(key);

            Long secondAttempt = redisTemplate.opsForValue()
                    .increment(key);

            Long thirdAttempt = redisTemplate.opsForValue()
                    .increment(key);

            assertThat(firstAttempt).isEqualTo(1L);
            assertThat(secondAttempt).isEqualTo(2L);
            assertThat(thirdAttempt).isEqualTo(3L);

            assertThat(redisTemplate.opsForValue().get(key))
                    .isEqualTo("3");

            assertThat(redisTemplate.getExpire(key))
                    .isNotNull()
                    .isPositive();

        } finally {
            redisTemplate.delete(key);
        }
    }
}