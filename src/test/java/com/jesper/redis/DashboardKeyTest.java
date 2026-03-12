package com.jesper.redis;
import com.jesper.redis.DashboardKey;
import com.jesper.redis.KeyPrefix;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class DashboardKeyTest {

    @Test
    void testDashboardKeyCreation() {
        KeyPrefix dashboardKey = DashboardKey.board;
        assertThat(dashboardKey.getPrefix()).isEqualTo("DashboardKey:board");
        assertThat(dashboardKey.expireSeconds()).isEqualTo(172800); // 2天秒数
    }
}