package org.example.server;

import com.google.gson.Gson;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.Config;

import java.io.IOException;

@WebServlet("/convert")
public class CurrencyConverterServlet extends HttpServlet {
    private Gson gson = new Gson();
    private Config config;

    @Override
    public void init() throws ServletException {
        config = Config.getInstance();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        String fromCurrency = req.getParameter("from");
        String toCurrency = req.getParameter("to");
        double amount;
        try {
            amount = Double.parseDouble(req.getParameter("amount"));
        } catch (NumberFormatException e){
            sendError(resp, "Incorrect sum format");
            return;
        }

        String apiKey = config.getApiKey();
        String baseApiUrl = config.getApiBaseUrl();

        String apiUrl = baseApiUrl + apiKey + "/pair" + fromCurrency + "/" + toCurrency + "/" + amount;




    }
}
