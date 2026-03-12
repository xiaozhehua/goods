package com.jesper.controller;

import com.jesper.mapper.OrderShippingMapper;
import com.jesper.model.OrderShipping;
import com.jesper.model.ResObject;
import com.jesper.util.Constant;
import com.jesper.util.DateUtil;
import com.jesper.util.PageUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.text.SimpleDateFormat;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

public class ShippingControllerTest {

    @InjectMocks
    private ShippingController shippingController;

    @Mock
    private OrderShippingMapper orderShippingMapper;

    @Mock
    private Model model;

    @Mock
    private RedirectAttributes redirectAttributes;

    private List<OrderShipping> orderShippingList;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        // 初始化模拟数据
        orderShippingList = new ArrayList<>();
        OrderShipping shipping1 = new OrderShipping();
        shipping1.setOrderId("1001");
        shipping1.setReceiverName("张三");
        shipping1.setReceiverPhone("010-12345678");
        shipping1.setReceiverMobile("13800001111");
        shipping1.setReceiverState("北京市");
        shipping1.setReceiverCity("北京市");
        shipping1.setReceiverDistrict("海淀区");
        shipping1.setReceiverAddress("中关村大街1号");
        shipping1.setReceiverZip("100000");
        shipping1.setCreated(new Date());
        shipping1.setUpdated(new Date());
        orderShippingList.add(shipping1);
    }

    @Test
    void testOrderManage_ListsOrderShippings_ReturnsViewName() {
        when(orderShippingMapper.selectAll()).thenReturn(orderShippingList);

        OrderShipping orderShipping = new OrderShipping();
        String view = shippingController.orderManage(orderShipping, 1, 50, 0, model);
        assertThat(view).isEqualTo("order/shippingManage");

        verify(model).addAttribute(eq("orderShippingList"), anyList());
    }

    @Test
    void testOrderManage_WithPagination_ShouldSetPageHTML() {
        when(orderShippingMapper.selectAll()).thenReturn(orderShippingList);

        OrderShipping orderShipping = new OrderShipping();
        String view = shippingController.orderManage(orderShipping, 1, 20, 0, model);
        verify(model).addAttribute(eq("pageHTML"), anyString());
    }

    @Test
    void testShippingEditState_DeleteOrderShipping() {
        OrderShipping orderShipping = new OrderShipping();
        orderShipping.setOrderId("1001");

        ResObject<Object> response = shippingController.shippingEditState(orderShipping);
        verify(orderShippingMapper).deleteByPrimaryKey("1001");

        assertThat(response.getResCode()).isEqualTo(Constant.Code01);
        assertThat(response.getResMessage()).isEqualTo(Constant.Msg01);
    }
}
