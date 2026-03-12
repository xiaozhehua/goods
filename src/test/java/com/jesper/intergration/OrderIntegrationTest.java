package com.jesper.intergration;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;

import java.net.URI;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 集成测试订单管理模块：
 * - 订单查询
 * - 订单退款审批
 * - 发货信息查看
 * - 物流公司管理
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class OrderIntegrationTest {

    private final TestRestTemplate restTemplate = new TestRestTemplate();
    private String baseUrl = "http://localhost:8080";

    /**
     * 登录接口并返回响应
     */
    private ResponseEntity<String> login(String username, String password) {
        String loginUrl = baseUrl + "/user/login";

        MultiValueMap<String, String> loginBody = new LinkedMultiValueMap<>();
        loginBody.add("userName", username);
        loginBody.add("password", password);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(loginBody, headers);

        return restTemplate.postForEntity(loginUrl, request, String.class);
    }

    /**
     * 创建带 Cookie 的请求头
     */
    private <T> HttpEntity<T> withCookie(T body, String cookie) {
        HttpHeaders headers = new HttpHeaders();
        if (cookie != null) {
            headers.set(HttpHeaders.COOKIE, cookie);
        }
        return new HttpEntity<>(body, headers);
    }

    @Test
    void testOrderAndShipping() throws Exception {

        // 1. 登录
        ResponseEntity<String> loginResponse = login("gmn", "123456");

        // 2. 提取 Cookie
        List<String> cookies = loginResponse.getHeaders().get(HttpHeaders.SET_COOKIE);
        String cookie = (cookies != null && !cookies.isEmpty()) ? cookies.get(0) : null;
        assertThat(cookie).isNotNull();

        // 3. 检查跳转是否成功
        assertThat(loginResponse.getStatusCode()).isEqualTo(HttpStatus.FOUND);
        URI dashboardUri = loginResponse.getHeaders().getLocation();
        assertThat(dashboardUri.getPath()).contains("/dashboard");


        // ============================
        // ✅ 1. 订单查询查看
        // ============================
        String orderManageUrl = baseUrl + "/user/orderManage_0_0_0?paymentType=0&status=5&minOrderTimeStr=&maxOrderTimeStr=";
        ResponseEntity<String> orderManageResponse = restTemplate.exchange(
                orderManageUrl,
                HttpMethod.GET,
                withCookie((Object)null, cookie),
                String.class
        );

        String orderResponseBody = orderManageResponse.getBody();
        assertThat(orderResponseBody).isNotNull().contains("金立 S5.1");


        // ============================
        // ✅ 2. 订单退款审批（orderId=3110，退款成功 status=3）
        // ============================
        String orderCheckUrl = baseUrl + "/user/orderCheck?orderId=3110";
        ResponseEntity<String> orderCheckResponse = restTemplate.exchange(
                orderCheckUrl,
                HttpMethod.GET,
                withCookie((Object)null, cookie),
                String.class
        );
        String checkResponseBody = orderCheckResponse.getBody();
        assertThat(checkResponseBody).isNotNull();


        // 提交退款审批表单（POST /user/orderCheck）
        String orderCheckPostUrl = baseUrl + "/user/orderCheck";
        MultiValueMap<String, Object> checkPostBody = new LinkedMultiValueMap<>();
        checkPostBody.add("orderId", "3110");
        checkPostBody.add("refundStatus", 3); // 退款成功

        ResponseEntity<String> postCheckResponse = restTemplate.postForEntity(
                orderCheckPostUrl,
                withCookie(checkPostBody, cookie),
                String.class
        );
        assertThat(postCheckResponse.getStatusCode()).isEqualTo(HttpStatus.FOUND);


        // ============================
        // ✅ 3. 发货信息查看
        // ============================
        String shippingManageUrl = baseUrl + "/user/shippingManage_0_0_0";
        ResponseEntity<String> shippingResponse = restTemplate.exchange(
                shippingManageUrl,
                HttpMethod.GET,
                withCookie((Object)null, cookie),
                String.class
        );

        String shippingBody = shippingResponse.getBody();
        assertThat(shippingBody).isNotNull()
                .contains("文明路212号")
                .contains("310001");


        // ============================
        // ✅ 4. 新增物流公司并验证
        // ============================

        // 提交新增物流公司
        String deliveryEditUrl = baseUrl + "/user/deliveryEdit";
        MultiValueMap<String, Object> deliveryBody = new LinkedMultiValueMap<>();
        String companyName = "Test Logistics Company";
        String companyCode = "TEST123";
        String sortLetter = "T";
        deliveryBody.add("deliveryName", companyName);
        deliveryBody.add("deliveryCode", companyCode);
        deliveryBody.add("deliverySort", sortLetter);

        ResponseEntity<String> deliveryPostResponse = restTemplate.postForEntity(
                deliveryEditUrl,
                withCookie(deliveryBody, cookie),
                String.class
        );
        assertThat(deliveryPostResponse.getStatusCode()).isEqualTo(HttpStatus.FOUND);

        // 进入物流管理页面验证是否出现新公司
        String deliveryManageUrl = baseUrl + "/user/deliveryManage";
        ResponseEntity<String> deliveryListResponse = restTemplate.exchange(
                deliveryManageUrl,
                HttpMethod.GET,
                withCookie((Object)null, cookie),
                String.class
        );

        String deliveryListBody = deliveryListResponse.getBody();
        assertThat(deliveryListBody).contains("Test Logistics");
    }
}
