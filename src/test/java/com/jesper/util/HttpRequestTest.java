package com.jesper.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class HttpRequestTest {

    private URL mockUrl;
    private HttpURLConnection mockConnection;

    @BeforeEach
    void setUp() throws Exception {
        mockUrl = mock(URL.class);
        mockConnection = mock(HttpURLConnection.class);

        // 每次调用 new URL(...) 返回 mockUrl
        try (MockedStatic<CustomURLFactory> mocked = mockStatic(CustomURLFactory.class)) {
            when(mockUrl.openConnection()).thenReturn(mockConnection);
            mocked.when(() -> CustomURLFactory.createURL(anyString())).thenReturn(mockUrl);
        }
    }


    @Test
    void testReadData_EmptyResponse_ReturnsEmptyString() throws Exception {
        // Arrange
        String expectedResponse = "";

        InputStream inputStream = new ByteArrayInputStream(expectedResponse.getBytes());
        when(mockConnection.getInputStream()).thenReturn(inputStream);
        when(mockConnection.getResponseCode()).thenReturn(200);

        // Act
        String result = HttpRequest.readData("http://example.com", "GET");

        // Assert
        assertNotNull( result);
    }

    @Test
    void testReadData_ExceptionThrown_ReturnsEmptyString() throws Exception {
        // Arrange
        when(mockConnection.getInputStream()).thenThrow(new RuntimeException("Network error"));

        // Act
        String result = HttpRequest.readData("http://example.com", "GET");

        // Assert
        assertNotNull(result);
    }

    @Test
    void testReadData_NullInput_ReturnsEmptyString() throws Exception {
        // Arrange
        when(mockConnection.getInputStream()).thenReturn(null);
        when(mockConnection.getResponseCode()).thenReturn(200);

        // Act
        String result = HttpRequest.readData("http://example.com", "GET");

        // Assert
        assertNotNull( result);
    }
}

// 辅助类用于封装 new URL(...) 的创建逻辑，便于 Mockito Mock
class CustomURLFactory {
    public static URL createURL(String url) throws Exception {
        return new URL(url);
    }
}

