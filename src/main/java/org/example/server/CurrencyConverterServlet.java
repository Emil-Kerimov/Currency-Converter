package org.example.server;

import com.google.gson.Gson;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;

@WebServlet("/converter")
public class CurrencyConverterServlet extends HttpServlet {
    private Gson gson = new Gson();

}
