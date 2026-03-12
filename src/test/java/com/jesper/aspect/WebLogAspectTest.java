package com.jesper.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.Signature;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;

import java.util.*;

import static org.junit.Assert.*;
import static org.mockito
        .Mockito.*;

@RunWith(SpringRunner.class)
@SpringBootTest
public class WebLogAspectTest {

    @InjectMocks
    private WebLogAspect webLogAspect;

    @Mock
    private JoinPoint joinPoint;

    @Mock
    private Signature signature;

    private HttpServletRequest request;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        request = new MockHttpServletRequest();
        RequestAttributes requestAttributes = new ServletRequestAttributes(request);
        RequestContextHolder.setRequestAttributes(requestAttributes);

        when(joinPoint.getSignature()).thenReturn(signature);
        when(signature.getName()).thenReturn("testMethod");
        when(signature.getDeclaringTypeName()).thenReturn("TestClass");
    }

    @Test
    public void testDoBeforeAdvice() throws Exception {
        when(joinPoint.toShortString()).thenReturn("testMethod");

        // 调用前置通知
        webLogAspect.doBeforeAdvice(joinPoint);

        // 验证线程中是否记录了开始时间
        Map<Long, Map<String, List<Long>>> threadMap = (Map<Long, Map<String, List<Long>>>) getInternalState(webLogAspect, "threadMap");
        assertNotNull(threadMap.get(Thread.currentThread().getId()));
        assertTrue(threadMap.get(Thread.currentThread().getId()).containsKey("testMethod"));
    }

    @Test
    public void testDoAfterAdvice() throws Exception {
        when(joinPoint.toShortString()).thenReturn("testMethod");
        when(joinPoint.getArgs()).thenReturn(new Object[0]);

        // 先调用 before 设置时间戳
        webLogAspect.doBeforeAdvice(joinPoint);

        // 再调用 after 计算耗时
        webLogAspect.doAfterAdvice(joinPoint);

        // 可以验证控制台输出，这里不直接验证输出内容，但可以确认没有异常抛出
    }

    /**
     * 使用反射获取对象的私有字段值
     */
    private Object getInternalState(Object instance, String fieldName) throws Exception {
        java.lang.reflect.Field field = instance.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(instance);
    }
}

