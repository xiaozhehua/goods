package com.jesper.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class ExcelUtilTest {

    private List<User> userList;
    private LinkedHashMap<String, String> fieldMap;

    @BeforeEach
    void setUp() {
        userList = new ArrayList<>();
        userList.add(new User("Alice", 25));
        userList.add(new User("Bob", 30));

        fieldMap = new LinkedHashMap<>();
        fieldMap.put("username", "用户名");
        fieldMap.put("age", "年龄");
    }

    @Test
    void testExcelToList_MissingRequiredFields_ThrowsException() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try {
            ExcelUtil.listToExcel(userList, fieldMap, "用户列表", out);
        } catch (ExcelException e) {
            throw new RuntimeException(e);
        }

        ByteArrayInputStream in = new ByteArrayInputStream(out.toByteArray());

        LinkedHashMap<String, String> wrongFieldMap = new LinkedHashMap<>();
        wrongFieldMap.put("nonExistentField", "不存在的字段");

        assertThatThrownBy(() -> {
            ExcelUtil.excelToList(in, "用户列表", User.class, wrongFieldMap, null);
        }).isInstanceOf(Exception.class)
                .hasMessageContaining("Excel中缺少必要的字段，或字段名称有误");
    }
}

// 辅助类：User
class User {
    private String username;
    private int age;

    public User() {}

    public User(String username, int age) {
        this.username = username;
        this.age = age;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }
}

// 辅助类：Student 和 College
class Student {
    private String name;
    private College college;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public College getCollege() {
        return college;
    }

    public void setCollege(College college) {
        this.college = college;
    }
}

class College {
    private String name;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
