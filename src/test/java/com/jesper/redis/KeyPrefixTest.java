package com.jesper.redis;
// 文件名: KeyPrefixTest.java
import com.jesper.redis.KeyPrefix;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class KeyPrefixTest {

    @Test
    void testKeyPrefixImplementation() {
        KeyPrefix prefix = new KeyPrefix() {
            @Override
            public int expireSeconds() {
                return 3600;
            }

            @Override
            public String getPrefix() {
                return "test:";
            }
        };

        assertThat(prefix.expireSeconds()).isEqualTo(3600);
        assertThat(prefix.getPrefix()).isEqualTo("test:");
    }
}

