package org.example.server;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.Config;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.Mock;

import java.io.PrintWriter;
import java.io.StringWriter;

import static org.mockito.Mockito.when;

class CurrencyConverterServletTest {
    @Mock
    private HttpServletRequest request;
    @Mock
    private HttpServletResponse response;
    @Mock
    private Config config;
    private CurrencyConverterServlet servlet;
    private StringWriter responseWriter;
    @BeforeEach
    void setUp() throws Exception {
        servlet = new CurrencyConverterServlet();
        responseWriter = new StringWriter();
        PrintWriter printWriter = new PrintWriter(responseWriter)

        when(response.getWriter()).thenReturn(printWriter);

        var configField = CurrencyConverterServlet.class.getDeclaredField("config");
        configField.setAccessible(true);
        configField.set(servlet, config);

        when(config.getApiKey()).thenReturn("test-api-key");
        when(config.getApiBaseUrl()).thenReturn("https://v6.exchangerate-api.com/v6/");
    }


}