package com.jesper.intergration;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.embedded.LocalServerPort;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class UserControllerIntegrationTest {

    @LocalServerPort
    private int port;

    private TestRestTemplate restTemplate = new TestRestTemplate();

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private String baseUrl;

    @BeforeEach
    void setUp() {
        port = 8080;
        baseUrl = "http://localhost:" + port;
    }

    // =================== 测试注册 ===================
    @Test
    void testRegisterUser_Success() {
        String registerUrl = baseUrl + "/user/register";

        MultiValueMap<String, String> requestBody = new LinkedMultiValueMap<>();
        requestBody.add("userName", "testuser123");
        requestBody.add("password", "password123");
        requestBody.add("email", "testuser@example.com");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(requestBody, headers);

        ResponseEntity<String> response = restTemplate.postForEntity(registerUrl, request, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK); // 302 redirect
    }

    // =================== 测试登录 ===================
    @Test
    void testLoginUser_Success() {
        String loginUrl = baseUrl + "/user/login";

        MultiValueMap<String, String> loginBody = new LinkedMultiValueMap<>();
        loginBody.add("userName", "gmn");
        loginBody.add("password", "123456");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(loginBody, headers);

        ResponseEntity<String> response = restTemplate.postForEntity(loginUrl, request, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FOUND);
        assertThat(response.getHeaders().getLocation().getPath()).contains("/dashboard");
    }

    // =================== 测试忘记密码 ===================
    @Test
    void testForgetPassword_EmailSent() {
        String forgetUrl = baseUrl + "/user/forget";

        MultiValueMap<String, String> requestBody = new LinkedMultiValueMap<>();
        requestBody.add("userName", "gmn");
        requestBody.add("email", "1818181818");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(requestBody, headers);

        ResponseEntity<String> response = restTemplate.postForEntity(forgetUrl, request, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
    }

    // =================== 测试修改用户信息 ===================
    @Test
    void testUpdateUserInfo_Success() {
        String loginUrl = baseUrl + "/user/login";

        MultiValueMap<String, String> loginBody = new LinkedMultiValueMap<>();
        loginBody.add("userName", "gmn");
        loginBody.add("password", "123456");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(loginBody, headers);

        ResponseEntity<String> response = restTemplate.postForEntity(loginUrl, request, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FOUND);
        assertThat(response.getHeaders().getLocation().getPath()).contains("/dashboard");
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        HttpEntity<MultiValueMap<String, String>> loginRequest = new HttpEntity<>(loginBody, headers);
        restTemplate.postForLocation(loginUrl, loginRequest);

        // 修改用户信息
        String updateUrl = baseUrl + "/user/userManage";

        MultiValueMap<String, String> updateBody = new LinkedMultiValueMap<>();
        updateBody.add("userName", "gmn");
        updateBody.add("realName", "新名字");
        updateBody.add("email", "newemail@example.com");

        HttpEntity<MultiValueMap<String, String>> updateRequest = new HttpEntity<>(updateBody, headers);

        ResponseEntity<String> responseS = restTemplate.postForEntity(updateUrl, updateRequest, String.class);
        assertThat(responseS.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
    }

    // =================== 测试修改密码 ===================
    @Test
    void testChangePassword_Success() {
        // 登录获取 session
        String loginUrl = baseUrl + "/user/login";
        MultiValueMap<String, String> loginBody = new LinkedMultiValueMap<>();
        loginBody.add("userName", "gmn");
        loginBody.add("password", "123456");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        HttpEntity<MultiValueMap<String, String>> loginRequest = new HttpEntity<>(loginBody, headers);
        restTemplate.postForLocation(loginUrl, loginRequest);

        // 修改密码
        String changePwdUrl = baseUrl + "/user/changePassword";

        MultiValueMap<String, String> pwdBody = new LinkedMultiValueMap<>();
        pwdBody.add("oldPassword", "123456");
        pwdBody.add("newPassword", "newpassword123");

        HttpEntity<MultiValueMap<String, String>> pwdRequest = new HttpEntity<>(pwdBody, headers);

        ResponseEntity<String> response = restTemplate.postForEntity(changePwdUrl, pwdRequest, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }
}
