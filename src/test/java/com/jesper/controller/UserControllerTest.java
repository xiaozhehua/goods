package com.jesper.controller;

import com.jesper.mapper.UserMapper;
import com.jesper.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpSession;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class UserControllerTest {

    @InjectMocks
    private UserController userController;

    @Mock
    private UserMapper userMapper;

    @Mock
    private JavaMailSender mailSender;

    @Mock
    private HttpSession httpSession;

    @Mock
    private Model model;

    @Mock
    private RedirectAttributes redirectAttributes;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // =================== 登录测试 ===================

    @Test
    void testLoginPost_Success() {
        User inputUser = new User();
        inputUser.setUserName("testuser");
        inputUser.setPassword("password");

        User dbUser = new User();
        dbUser.setId(1);
        dbUser.setUserName("testuser");
        dbUser.setPassword("password");

        when(userMapper.selectByNameAndPwd(inputUser)).thenReturn(dbUser);

        String result = userController.loginPost(inputUser, model);

        verify(httpSession).setAttribute(eq("user"), eq(dbUser));
        assertEquals("redirect:dashboard", result);
    }

    @Test
    void testLoginPost_Failure() {
        User inputUser = new User();
        inputUser.setUserName("wronguser");
        inputUser.setPassword("wrongpass");

        when(userMapper.selectByNameAndPwd(inputUser)).thenReturn(null);

        String result = userController.loginPost(inputUser, model);

        verify(model).addAttribute(eq("error"), eq("用户名或密码错误，请重新登录！"));
        assertEquals("login", result);
    }

    // =================== 注册测试 ===================

    @Test
    void testRegisterPost_Success() {
        User user = new User();
        user.setUserName("newuser");
        user.setEmail("new@example.com");

        doThrow(new RuntimeException("User not found")).when(userMapper).selectIsName(user);

        String result = userController.registerPost(user, model);

        verify(userMapper).insert(user);
        verify(model).addAttribute(eq("error"), eq("恭喜您，注册成功！"));
        assertEquals("login", result);
    }

    @Test
    void testRegisterPost_UserAlreadyExists() {
        User user = new User();
        user.setUserName("existinguser");

        when(userMapper.selectIsName(user)).thenReturn(1);

        String result = userController.registerPost(user, model);

        verify(model).addAttribute(eq("error"), eq("该账号已存在！"));
        assertEquals("register", result);

    }

    // =================== 忘记密码测试 ===================

    @Test
    void testForgetPost_UserNotFound() {
        User user = new User();
        user.setUserName("nonexistent");

        when(userMapper.selectPasswordByName(user)).thenReturn(null);

        String result = userController.forgetPost(user, model);

        verify(model).addAttribute(eq("error"), eq("帐号不存在或邮箱不正确！"));
        assertEquals("forget", result);
    }

    @Test
    void testForgetPost_EmailSentSuccessfully() {
        User user = new User();
        user.setUserName("testuser");
        user.setEmail("test@example.com");

        when(userMapper.selectPasswordByName(user)).thenReturn("mypassword");

        String result = userController.forgetPost(user, model);

        verify(mailSender).send(any(SimpleMailMessage.class));
        verify(model).addAttribute(eq("error"), eq("密码已发到您的邮箱,请查收！"));
        assertEquals("forget", result);
    }

    // =================== 用户管理测试 ===================

    @Test
    void testUserManageGet() {
        User sessionUser = new User();
        sessionUser.setUserName("loggedinuser");

        when(httpSession.getAttribute("user")).thenReturn(sessionUser);
        when(userMapper.selectByNameAndPwd(sessionUser)).thenReturn(sessionUser);

        String result = userController.userManageGet(model);

        verify(model).addAttribute(eq("user"), eq(sessionUser));
        assertEquals("user/userManage", result);
    }

    @Test
    void testUserManagePost_UpdateSuccess() {
        User user = new User();
        user.setId(1);
        user.setUserName("updateduser");

        when(userMapper.update(user)).thenReturn(1);

        String result = userController.userManagePost(model, user, httpSession);

        verify(httpSession).setAttribute(eq("user"), eq(user));
        assertEquals("redirect:userManage", result);
    }
}

