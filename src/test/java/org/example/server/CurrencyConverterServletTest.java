package org.example.server;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.Config;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.PrintWriter;
import java.io.StringWriter;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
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
        PrintWriter printWriter = new PrintWriter(responseWriter);

        when(response.getWriter()).thenReturn(printWriter);
        servlet.init();
    }

    @Test
    void testDoGet_WithValidParameters() throws Exception {
        when(request.getParameter("amount")).thenReturn("100");
        when(request.getParameter("from")).thenReturn("USD");
        when(request.getParameter("to")).thenReturn("UAH");

        servlet.doGet(request, response);

        String jsonResponse = responseWriter.toString();
        System.out.printf("jsonResponse: %s\n", jsonResponse);
        assertTrue(jsonResponse.contains("convertedAmount"));
        assertTrue(jsonResponse.contains("rate"));

    }

    @Test
    void testDoGet_WithInvalidAmount() throws Exception {
        when(request.getParameter("amount")).thenReturn("invalid");
        when(request.getParameter("from")).thenReturn("USD");
        when(request.getParameter("to")).thenReturn("UAH");

        servlet.doGet(request, response);

        String jsonResponse = responseWriter.toString();
        assertTrue(jsonResponse.contains("error"));
        assertTrue(jsonResponse.contains("Incorrect amount format"));
    }

    @Test
    void testDoGet_WithMissingParameters() throws Exception {
        when(request.getParameter("amount")).thenReturn("100");
        when(request.getParameter("from")).thenReturn(null);
        when(request.getParameter("to")).thenReturn("UAH");

        servlet.doGet(request, response);

        String jsonResponse = responseWriter.toString();
        assertTrue(jsonResponse.contains("error"));
    }

}