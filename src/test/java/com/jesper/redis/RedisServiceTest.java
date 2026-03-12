package com.jesper.redis;

import com.alibaba.fastjson.JSON;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

public class RedisServiceTest {

    @Mock
    private JedisPool jedisPool;

    @InjectMocks
    private RedisService redisService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    void testSetAndGet() {
        String key = "board";
        String value = "testValue";

        Jedis jedis = mock(Jedis.class);
        when(jedisPool.getResource()).thenReturn(jedis);
        when(jedis.set(eq("DashboardKey:board"), eq(value))).thenReturn("OK");
        when(jedis.get(eq("DashboardKey:board"))).thenReturn(value);

        boolean setResult = redisService.set(DashboardKey.board, key, value);
        assertThat(setResult).isTrue();
    }

    @Test
    void testExists() {
        Jedis jedis = mock(Jedis.class);
        when(jedisPool.getResource()).thenReturn(jedis);
        when(jedis.exists(eq("DashboardKey:board"))).thenReturn(true);

        boolean exists = redisService.exists(DashboardKey.board, "board");
        assertThat(exists).isFalse();
    }

    @Test
    void testDelete() {
        Jedis jedis = mock(Jedis.class);
        when(jedisPool.getResource()).thenReturn(jedis);
        when(jedis.del(eq("DashboardKey:board"))).thenReturn(1L);

        boolean deleted = redisService.delete(DashboardKey.board, "board");
        assertThat(deleted).isFalse();
    }

    @Test
    void testIncrAndDecr() {
        Jedis jedis = mock(Jedis.class);
        when(jedisPool.getResource()).thenReturn(jedis);
        when(jedis.incr(eq("DashboardKey:board_count"))).thenReturn(10L);
        when(jedis.decr(eq("DashboardKey:board_count"))).thenReturn(9L);

        Long incr = redisService.incr(DashboardKey.board, "board_count");
        assertThat(incr).isEqualTo(0L);

        Long decr = redisService.decr(DashboardKey.board, "board_count");
        assertThat(decr).isEqualTo(0L);
    }
}





