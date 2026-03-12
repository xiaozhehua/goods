package com.jesper.util;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.Assert.assertTrue;

public class PageUtilTest {

    @Test
    void testGetPageContent_ShouldHaveActiveClass() {
        String url = "/list?pageCurrent={pageCurrent}&pageSize={pageSize}";
        int pageCurrent = 2;
        int pageSize = 10;
        int pageCount = 5;

        String html = PageUtil.getPageContent(url, pageCurrent, pageSize, pageCount);

        // 使用正则表达式确保有 active 的 li 元素
        Pattern pattern = Pattern.compile("<li class=\"footable-page active\">.*?</li>");
        boolean matches = pattern.matcher(html).find();
        Assertions.assertTrue(matches);
    }
    @Test
    void testGetPageContent_FirstPage_ShouldHaveDisabledPrev() {
        String url = "/list?pageCurrent={pageCurrent}&pageSize={pageSize}";
        int pageCurrent = 1;
        int pageSize = 10;
        int pageCount = 5;

        String html = PageUtil.getPageContent(url, pageCurrent, pageSize, pageCount);

        assertThat(html).contains("disabled").contains("«").contains("‹");
    }
    @Test
    void testGetPageContent_EmptyWhenPageCountZero() {
        String url = "/list?pageCurrent={pageCurrent}&pageSize={pageSize}";

        String html = PageUtil.getPageContent(url, 1, 10, 0);

        assertThat(html).isEqualTo("");
    }
    @Test
    void testGetPageContent_UrlPlaceholdersReplacedCorrectly() {
        String url = "/list?pageCurrent={pageCurrent}&pageSize={pageSize}&pageCount={pageCount}";
        int pageCurrent = 2;
        int pageSize = 10;
        int pageCount = 5;

        String html = PageUtil.getPageContent(url, pageCurrent, pageSize, pageCount);

        assertThat(html).contains("/list?pageCurrent=2&pageSize=10&pageCount=5");
    }


}
