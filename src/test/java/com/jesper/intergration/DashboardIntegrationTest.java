package com.jesper.intergration;

import org.junit.jupiter.api.*;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import java.net.URI;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class DashboardIntegrationTest {

    private TestRestTemplate restTemplate = new TestRestTemplate();

    private String baseUrl = "http://localhost:8080";

    // 登录并获取跳转后的 cookie 或 session
    private ResponseEntity<String> login(String username, String password) {
        String loginUrl = baseUrl + "/user/login";

        MultiValueMap<String, String> loginBody = new LinkedMultiValueMap<>();
        loginBody.add("userName", username);
        loginBody.add("password", password);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(loginBody, headers);

        // ✅ 使用 withBasicAuth 或启用 cookie 支持
        return restTemplate.postForEntity(loginUrl, request, String.class);
    }

    @Test
    void testAccessDashboardAfterLogin() {
        // 1. 登录
        ResponseEntity<String> loginResponse = login("gmn", "123456");

        // 2. 检查登录是否成功（302 跳转到 /dashboard）
        assertThat(loginResponse.getStatusCode()).isEqualTo(HttpStatus.FOUND);
        URI dashboardUri = loginResponse.getHeaders().getLocation();
        assertThat(dashboardUri.getPath()).contains("/dashboard");

        // 3. 获取 dashboard 页面
        String dashboardUrl = baseUrl + dashboardUri.getPath();
        ResponseEntity<String> dashboardResponse = restTemplate.getForEntity(dashboardUrl, String.class);

        // 4. 验证是否成功加载页面内容
        String responseBody = dashboardResponse.getBody();
        assertThat(responseBody).isNotNull();

        // 5. 验证关键指标字段是否存在
        assertThat(responseBody).contains("当前月收入","3487","月订单数", "5","退单数","0");

        // 6. 验证图表数据部分是否存在
        assertThat(responseBody).contains("data2","data3");
    }

}
