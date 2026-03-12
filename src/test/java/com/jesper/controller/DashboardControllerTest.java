package com.jesper.controller;

import com.jesper.mapper.OrderMapper;
import com.jesper.model.Stats;
import com.jesper.redis.RedisService;
import com.jesper.util.RunnableThreadWebCount;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.ui.Model;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.assertj.core.api.Assertions.assertThat;

public class DashboardControllerTest {

    @InjectMocks
    private DashboardController dashboardController;

    @Mock
    private OrderMapper orderMapper;

    @Mock
    private RedisService redisService;

    @Mock
    private Model model;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testDashboard_ReturnsViewName() {
        when(redisService.get(any(), eq("mIncome"), eq(Long.class))).thenReturn(1000L);
        when(orderMapper.selectCurOrderNum()).thenReturn(50);

        String view = dashboardController.dashboard(model, new Stats());
        assertThat(view).isEqualTo("dashboard");
    }

    @Test
    void testDashboard_WithNullValuesFromRedis() {
        when(redisService.get(any(), eq("mIncome"), eq(Long.class))).thenReturn(null);
        when(orderMapper.selectCurPayment()).thenReturn(1500L);

        when(redisService.get(any(), eq("lastIncome"), eq(Long.class))).thenReturn(null);
        when(orderMapper.selectLastPayment()).thenReturn(1200L);

        when(redisService.get(any(), eq("curOrderNum"), eq(Integer.class))).thenReturn(null);
        when(orderMapper.selectCurOrderNum()).thenReturn(60);

        when(redisService.get(any(), eq("preOrderNum"), eq(Integer.class))).thenReturn(null);
        when(orderMapper.selectLastOrderNum()).thenReturn(45);

        when(orderMapper.selectCurRefundOrder()).thenReturn(5);
        when(orderMapper.selectLastRefundOrder()).thenReturn(3);

        String view = dashboardController.dashboard(model, new Stats());
        assertThat(view).isEqualTo("dashboard");
    }

    @Test
    void testDashboard_WithDataFromDatabase() {
        when(redisService.get(any(), eq("mIncome"), eq(Long.class))).thenReturn(null);
        when(orderMapper.selectCurPayment()).thenReturn(1500L);

        when(redisService.get(any(), eq("lastIncome"), eq(Long.class))).thenReturn(null);
        when(orderMapper.selectLastPayment()).thenReturn(1200L);

        when(redisService.get(any(), eq("curOrderNum"), eq(Integer.class))).thenReturn(null);
        when(orderMapper.selectCurOrderNum()).thenReturn(60);

        when(redisService.get(any(), eq("preOrderNum"), eq(Integer.class))).thenReturn(null);
        when(orderMapper.selectLastOrderNum()).thenReturn(45);

        when(orderMapper.selectCurRefundOrder()).thenReturn(5);
        when(orderMapper.selectLastRefundOrder()).thenReturn(3);

        String view = dashboardController.dashboard(model, new Stats());
        assertThat(view).isEqualTo("dashboard");
    }

    @Test
    void testDashboard_WithDateRangeData() {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DATE, -31);

        List<Integer> orderNumbers = new ArrayList<>();
        List<Integer> orderSums = new ArrayList<>();

        for (int i = 0; i < 31; i++) {
            orderNumbers.add(i * 2);
            orderSums.add(i * 100);
        }

        when(orderMapper.selectDayOrderNumByStr(anyString())).thenReturn(10);
        when(orderMapper.selectDayOrderSumByStr(anyString())).thenReturn(1000L);

        String view = dashboardController.dashboard(model, new Stats());
        assertThat(view).isEqualTo("dashboard");
    }

    @Test
    void testGetPer_CalculatesPercentageCorrectly() {
        String result = dashboardController.getPer(150, 100);
        assertThat(result).isEqualTo("0.33%");
    }

    @Test
    void testGetPer_WithZeroBaseValue() {
        String result = dashboardController.getPer(0, 100);
        assertThat(result).isEqualTo("-Infinity%");
    }

    @Test
    void testGetPer_WithEqualValues() {
        String result = dashboardController.getPer(100, 100);
        assertThat(result).isEqualTo("0.00%");
    }
}
