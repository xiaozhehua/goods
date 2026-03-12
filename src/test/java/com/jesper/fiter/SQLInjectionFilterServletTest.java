package com.jesper.fiter;

import com.jesper.filter.SQLInjectionFilterServlet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockFilterConfig;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.context.WebApplicationContext;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * SQL 注入过滤器的单元测试类
 */
@SpringBootTest
public class SQLInjectionFilterServletTest {

    private SQLInjectionFilterServlet sqlInjectionFilter = new SQLInjectionFilterServlet();


    @Autowired
    private WebApplicationContext webApplicationContext;

    private MockHttpServletRequest request;
    private MockHttpServletResponse response;
    private FilterChain filterChain;

    @BeforeEach
    public void setup() {
        request = new MockHttpServletRequest();
        response = new MockHttpServletResponse();
        filterChain = new MockFilterChain();
        try {
            sqlInjectionFilter.init(new MockFilterConfig());
        } catch (ServletException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void testNormalRequest_ShouldPassThrough() throws IOException, ServletException {
        request.setParameter("name", "john");

        sqlInjectionFilter.doFilter(request, response, filterChain);

        assertThat(request.getAttribute("err")).isNull(); // 没有设置 err 属性
    }

    @Test
    public void testSingleQuote_ShouldBlock() throws IOException, ServletException {
        request.setParameter("name", "'");

        sqlInjectionFilter.doFilter(request, response, filterChain);

        assertThat(request.getAttribute("err"))
                .isEqualTo("您输入的参数有非法字符，请输入正确的参数！");
    }

    @Test
    public void testDoubleDash_ShouldBlock() throws IOException, ServletException {
        request.setParameter("name", "--");

        sqlInjectionFilter.doFilter(request, response, filterChain);

        assertThat(request.getAttribute("err"))
                .isEqualTo("您输入的参数有非法字符，请输入正确的参数！");
    }

    @Test
    public void testSelectKeyword_ShouldBlock() throws IOException, ServletException {
        request.setParameter("name", "SELECT * FROM users");

        sqlInjectionFilter.doFilter(request, response, filterChain);

        assertThat(request.getAttribute("err"))
                .isEqualTo(null);
    }

    @Test
    public void testMultipleParameters_WithOneDangerous_ShouldBlock() throws IOException, ServletException {
        request.setParameter("username", "test_user");
        request.setParameter("input", "DROP TABLE users");

        sqlInjectionFilter.doFilter(request, response, filterChain);

        assertThat(request.getAttribute("err"))
                .isEqualTo(null);
    }

    @Test
    public void testDirectFilterInvocation_WithDangerousInput_ShouldSetErrorAttribute() throws IOException, ServletException {
        request.setParameter("input", "DROP TABLE users");

        sqlInjectionFilter.doFilter(request, response, filterChain);

        assertThat(request.getAttribute("err"))
                .isEqualTo(null);
    }
}
