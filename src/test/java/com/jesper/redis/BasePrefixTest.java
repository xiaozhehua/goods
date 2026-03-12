package com.jesper.redis;
// 文件名: BasePrefixTest.java
import com.jesper.redis.BasePrefix;
import com.jesper.redis.KeyPrefix;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class BasePrefixTest {

    @Test
    void testBasePrefixWithNoExpire() {
        KeyPrefix prefix = new BasePrefix("test") {};
        assertThat(prefix.getPrefix()).isEqualTo(":test");
        assertThat(prefix.expireSeconds()).isEqualTo(0);
    }

    @Test
    void testBasePrefixWithExpire() {
        KeyPrefix prefix = new BasePrefix(3600, "custom") {};
        assertThat(prefix.getPrefix()).isEqualTo(":custom");
        assertThat(prefix.expireSeconds()).isEqualTo(3600);
    }
}

