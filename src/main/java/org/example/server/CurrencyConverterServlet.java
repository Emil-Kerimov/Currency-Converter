package org.example.server;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.example.Config;
import org.example.models.ConversionResult;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

@WebServlet("/convert")
@Slf4j
public class CurrencyConverterServlet extends HttpServlet {
    private Gson gson = new Gson();
    private Config config;

    @Override
    public void init() throws ServletException {
        log.info("Init CurrencyConverterServlet");
        config = Config.getInstance();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        log.debug("start processing doGet");
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        String fromCurrency = req.getParameter("from");
        String toCurrency = req.getParameter("to");
        double amount;
        try {
            amount = Double.parseDouble(req.getParameter("amount"));
            log.debug("request params: from {}, to {}, amount {}", fromCurrency,toCurrency, amount);
        } catch (NumberFormatException e){
            sendError(resp, "Incorrect sum format");
            return;
        }

        String apiKey = config.getApiKey();
        String baseApiUrl = config.getApiBaseUrl();

        String apiUrl = baseApiUrl + apiKey + "/pair/" + fromCurrency + "/" + toCurrency + "/" + amount;

        try {
            URL url = new URL(apiUrl);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");

            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            String line;
            StringBuilder apiResponse = new StringBuilder();
            while ((line = bufferedReader.readLine()) != null){
                apiResponse.append(line);
            }
            bufferedReader.close();

            JsonObject jsonObject = JsonParser.parseString(apiResponse.toString()).getAsJsonObject();
            String result = jsonObject.get("result").getAsString();

            if("success".equals(result)){
                double conversionResult = jsonObject.get("conversion_result").getAsDouble();
                double rate = jsonObject.get("conversion_rate").getAsDouble();

                ConversionResult conversionResultObj = new ConversionResult(conversionResult, rate, fromCurrency, toCurrency);

                String jsonResult = gson.toJson(conversionResultObj);
                resp.getWriter().write(jsonResult);
            } else {
                sendError(resp, "error in reveiving data from currency service " + result);
            }
        } catch (Exception e){
            sendError(resp, "Error " + e.getMessage());
        }


    }
    private void sendError(HttpServletResponse response, String message) throws  IOException{
        log.warn("sending error to client: {}", message);
        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        JsonObject error = new JsonObject();
        error.addProperty("error", message);
        response.getWriter().write(gson.toJson(error));
    }
}
