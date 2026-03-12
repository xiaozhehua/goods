package com.jesper.redis;
// 文件名: RedisPoolFactoryTest.java
import com.jesper.redis.RedisConfig;
import com.jesper.redis.RedisPoolFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import redis.clients.jedis.JedisPool;

import static org.assertj.core.api.Assertions.assertThat;

public class RedisPoolFactoryTest {

    private RedisPoolFactory redisPoolFactory;
    private RedisConfig redisConfig;

    @BeforeEach
    void setUp() {
        redisConfig = new RedisConfig();
        redisConfig.setHost("localhost");
        redisConfig.setPort(6379);
        redisConfig.setPoolMaxIdle(500);
        redisConfig.setPoolMaxTotal(1000);
        redisConfig.setPoolMaxWait(500);
        redisConfig.setTimeout(10);

        redisPoolFactory = new RedisPoolFactory();
        redisPoolFactory.setRedisConfig(redisConfig);
    }

    @Test
    void testJedisPoolCreation() {
        JedisPool pool = redisPoolFactory.JedisPoolFactory();
        assertThat(pool).isNotNull();
    }
}
