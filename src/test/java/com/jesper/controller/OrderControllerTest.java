package com.jesper.controller;

import com.jesper.mapper.OrderItemMapper;
import com.jesper.mapper.OrderMapper;
import com.jesper.model.Order;
import com.jesper.model.OrderItem;
import com.jesper.util.DateUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpServletRequest;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

public class OrderControllerTest {

    @InjectMocks
    private OrderController orderController;

    @Mock
    private OrderMapper orderMapper;

    @Mock
    private OrderItemMapper orderItemMapper;

    @Mock
    private Model model;

    @Mock
    private HttpServletRequest request;

    @Mock
    private RedirectAttributes redirectAttributes;

    private List<Order> orderList;
    private List<OrderItem> orderItemList;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        // 初始化模拟数据
        orderList = new ArrayList<>();
        Order order1 = new Order();
        order1.setOrderId("1001");
        order1.setStatus(2);
        order1.setPaymentType(1);
        order1.setCreateTime(new Date());
        order1.setItemTitle("iPhone 14");
        order1.setTotalFee(9999L);
        order1.setNum(1);
        orderList.add(order1);

        orderItemList = new ArrayList<>();
        OrderItem item = new OrderItem();
        item.setTitle("iPhone 14");
        item.setTotalFee(9999L);
        item.setNum(1);
        item.setOrderId("1001");
        orderItemList.add(item);
    }

    @Test
    void testOrderManage_ReturnsViewName() {
        when(orderMapper.list(any(Order.class))).thenReturn(orderList);
        when(orderItemMapper.selectByPrimaryOrderKey("1001")).thenReturn(orderItemList.get(0));

        Order order = new Order();
        String view = orderController.orderManage(order, 1, 50, 0, model);

        assertThat(view).isEqualTo("order/orderManage");
        verify(model).addAttribute(eq("orderList"), anyList());
        verify(model).addAttribute(eq("order"), eq(order));
    }
    @Test
    void testOrderCheckPost_RedirectsAfterUpdate() {
        Order order = new Order();
        order.setOrderId("1001");
        order.setRefundStatus(3); // 退款成功

        String redirect = orderController.orderCheckPost(model, null, order, null);
        assertThat(redirect).isEqualTo("redirect:orderRefund_0_0_0");
        verify(orderMapper).updateByPrimaryKey(order);
    }

    @Test
    void testGetStatusStrById_ReturnsCorrectStatus() {
        assertThat(orderController.getStatusStrById(1)).isEqualTo("未付款");
        assertThat(orderController.getStatusStrById(2)).isEqualTo("已付款");
        assertThat(orderController.getStatusStrById(6)).isEqualTo("交易关闭");
    }

    @Test
    void testGetPaymentTypeById_ReturnsCorrectType() {
        assertThat(orderController.getPaymentTypeById(1)).isEqualTo("在线支付");
        assertThat(orderController.getPaymentTypeById(2)).isEqualTo("货到付款");
    }

    @Test
    void testGetbuyerRateStrById_ReturnsYesOrNo() {
        assertThat(orderController.getbuyerRateStrById(0)).isEqualTo("否");
        assertThat(orderController.getbuyerRateStrById(1)).isEqualTo("是");
    }

    @Test
    void testGetRefundStatusStr_ReturnsCorrectStatus() {
        assertThat(orderController.getRefundStatusStr(1)).isEqualTo("申请退款");
        assertThat(orderController.getRefundStatusStr(3)).isEqualTo("退款成功");
    }
}

