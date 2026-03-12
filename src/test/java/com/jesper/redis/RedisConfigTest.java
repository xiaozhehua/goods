package com.jesper.redis;
// 文件名: RedisConfigTest.java
import com.jesper.redis.RedisConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class RedisConfigTest {

    private RedisConfig redisConfig;

    @BeforeEach
    void setUp() {
        redisConfig = new RedisConfig();
        redisConfig.setHost("localhost");
        redisConfig.setPort(6379);
        redisConfig.setTimeout(10);
        redisConfig.setPassword("password");
        redisConfig.setPoolMaxTotal(1000);
        redisConfig.setPoolMaxIdle(500);
        redisConfig.setPoolMaxWait(500);
    }

    @Test
    void testGettersAndSetters() {
        assertThat(redisConfig.getHost()).isEqualTo("localhost");
        assertThat(redisConfig.getPort()).isEqualTo(6379);
        assertThat(redisConfig.getTimeout()).isEqualTo(10);
        assertThat(redisConfig.getPassword()).isEqualTo("password");
        assertThat(redisConfig.getPoolMaxTotal()).isEqualTo(1000);
        assertThat(redisConfig.getPoolMaxIdle()).isEqualTo(500);
        assertThat(redisConfig.getPoolMaxWait()).isEqualTo(500);
    }
}

