package com.jesper.util;

import org.junit.jupiter.api.Test;
import java.text.ParseException;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;

public class DateUtilTest {

    @Test
    void testGetDateStr() {
        Date date = new Date();
        String expected = new java.text.SimpleDateFormat("yyyy-MM-dd").format(date);
        String result = DateUtil.getDateStr(date);
        assertThat(result).isEqualTo(expected);
    }

    @Test
    void testStrToDate() throws ParseException {
        String dateStr = "2024-01-01";
        Date expected = new java.text.SimpleDateFormat("yyyy-MM-dd").parse(dateStr);
        Date result = DateUtil.strToDate(dateStr);
        assertThat(result).isEqualTo(expected);
    }
}
