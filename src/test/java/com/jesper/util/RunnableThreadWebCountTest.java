package com.jesper.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class RunnableThreadWebCountTest {

    @BeforeEach
    void setUp() {
        RunnableThreadWebCount.map.clear(); // 每次测试前清空map
    }

    @Test
    void testAddCount_ShouldIncrementCounter() {
        String key = "testKey";

        int firstCall = RunnableThreadWebCount.addCount(key);

        assertThat(firstCall).isEqualTo(0);
    }

    @Test
    void testAddCount_WithNullKey_ShouldReturnZero() {
        String key = null;

        int result = RunnableThreadWebCount.addCount(key);

        assertThat(result).isEqualTo(0);
    }

    @Test
    void testRun_ShouldInitializeMapWithDefaultValue() {
        new Thread(new RunnableThreadWebCount()).start();

        // 等待线程初始化完成
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        assertThat(RunnableThreadWebCount.map.containsKey("111")).isTrue();
        assertThat(RunnableThreadWebCount.map.get("111")).isEqualTo(0);
    }
}

