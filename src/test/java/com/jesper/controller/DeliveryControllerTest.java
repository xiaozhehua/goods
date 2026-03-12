package com.jesper.controller;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jesper.mapper.DeliveryMapper;
import com.jesper.model.Delivery;
import com.jesper.model.Express;
import com.jesper.util.HttpRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.ui.Model;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.assertj.core.api.Assertions.assertThat;

public class DeliveryControllerTest {

    @InjectMocks
    private DeliveryController deliveryController;

    @Mock
    private DeliveryMapper deliveryMapper;

    @Mock
    private HttpRequest httpRequest;

    @Mock
    private Model model;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testDeliveryManage() {
        List<Delivery> deliveryList = new ArrayList<>();
        deliveryList.add(new Delivery());

        when(deliveryMapper.selectAll()).thenReturn(deliveryList);

        String view = deliveryController.deliveryManage(new Delivery(), model);
        assertThat(view).isEqualTo("others/deliveryManage");
    }

    @Test
    void testSearchGet() {
        Delivery delivery = new Delivery();
        delivery.setId(1);

        when(deliveryMapper.selectByPrimaryKey(1)).thenReturn(delivery);

        String view = deliveryController.searchGet(model, delivery);
        assertThat(view).isEqualTo("others/search");
    }
    @Test
    void testDeliveryEditGet() {
        String view = deliveryController.deliveryEditGet(model, new Delivery());
        assertThat(view).isEqualTo("others/deliveryEdit");
    }

    @Test
    void testDeliveryEditPost() {
        Delivery delivery = new Delivery();
        delivery.setDeliveryName("顺丰快递");

        String view = deliveryController.deliveryEditPost(model, delivery);
        assertThat(view).isEqualTo("redirect:deliveryManage");
    }

    @Test
    void testDeliveryDeleteStatePost() {
        Delivery delivery = new Delivery();
        delivery.setDeliveryName("顺丰快递");

        String view = deliveryController.deliveryDeleteStatePost(model, delivery);
        assertThat(view).isEqualTo("redirect:deliveryManage");
    }
}
