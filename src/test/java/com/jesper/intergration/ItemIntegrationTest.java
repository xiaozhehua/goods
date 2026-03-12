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
 * 集成测试商品管理功能，包括查询、删除、恢复及库存状态检查。
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class ItemIntegrationTest {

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
    void testItemAndStockStatus() throws Exception {

        // 1. 登录
        ResponseEntity<String> loginResponse = login("gmn", "123456");

        // 2. 提取 Cookie
        List<String> cookies = loginResponse.getHeaders().get(HttpHeaders.SET_COOKIE);
        String cookie = (cookies != null && !cookies.isEmpty()) ? cookies.get(0) : null;
        assertThat(cookie).isNotNull();

        // 3. 检查是否跳转成功
        assertThat(loginResponse.getStatusCode()).isEqualTo(HttpStatus.FOUND);
        URI dashboardUri = loginResponse.getHeaders().getLocation();
        assertThat(dashboardUri.getPath()).contains("/dashboard");
        // 4. 查询商品列表（GET 请求，携带 Cookie）
        String itemManageUrl = baseUrl + "/user/itemManage_0_0_0";
        ResponseEntity<String> itemManageResponse = restTemplate.exchange(
                itemManageUrl,
                HttpMethod.GET,
                withCookie((Object) null, cookie), // 使用通用 HttpEntity 构造
                String.class
        );
        String responseBody = itemManageResponse.getBody();
        assertThat(responseBody).isNotNull().contains("三星 W999 黑色 电信3G手机");


        Long newItemId = 35719L;

        // 5. 删除商品（POST 请求，携带 Cookie）
        String deleteItemUrl = baseUrl + "/user/itemEditState";
        MultiValueMap<String, Object> deleteItemBody = new LinkedMultiValueMap<>();
        deleteItemBody.add("id", newItemId);

        ResponseEntity<String> deleteItemResponse = restTemplate.postForEntity(
                deleteItemUrl,
                withCookie(deleteItemBody, cookie),
                String.class
        );
        assertThat(deleteItemResponse.getStatusCode()).isEqualTo(HttpStatus.OK);

        // 6. 进入回收站并验证存在该商品
        String recoverUrl = baseUrl + "/user/recoverManage_0_0_0";
        ResponseEntity<String> recoverResponse = restTemplate.exchange(
                recoverUrl,
                HttpMethod.GET,
                withCookie((Object) null, cookie),
                String.class
        );
        String recoverBody = recoverResponse.getBody();
        assertThat(recoverBody).contains("三星 W999 黑色 电信3G手机");

        // 7. 恢复商品（POST 请求，携带 Cookie）
        String restoreUrl = baseUrl + "/user/reItemEditState"; // 根据 ReItemController 路径
        MultiValueMap<String, Object> restoreBody = new LinkedMultiValueMap<>();
        restoreBody.add("id", newItemId);

        ResponseEntity<String> restoreResponse = restTemplate.postForEntity(
                restoreUrl,
                withCookie(restoreBody, cookie),
                String.class
        );
        assertThat(restoreResponse.getStatusCode()).isEqualTo(HttpStatus.OK);

        // 8. 检查库存管理页是否包含库存不足和积货提醒
        String stockManageUrl = baseUrl + "/user/stockManage_0_0_0";
        ResponseEntity<String> stockManageResponse = restTemplate.exchange(
                stockManageUrl,
                HttpMethod.GET,
                withCookie((Object) null, cookie),
                String.class
        );
        String stockResponseBody = stockManageResponse.getBody();
        assertThat(stockResponseBody).isNotNull();

        // ✅ 断言包含库存不足（danger）和积货提醒（info）
        assertThat(stockResponseBody).contains("<td class=\"danger\">99999</td>");
        assertThat(stockResponseBody).contains("<td class=\"info\">9</td>");

    }
}
