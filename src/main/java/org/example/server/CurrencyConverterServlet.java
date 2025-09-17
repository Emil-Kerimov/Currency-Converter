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
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@WebServlet("/convert")
@Slf4j
public class CurrencyConverterServlet extends HttpServlet {
    private final Gson gson = new Gson();
    private Config config;

    private Map<String, Double> rateCache = new ConcurrentHashMap<>();
    private ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);

    @Override
    public void init() throws ServletException {
        log.debug("Init CurrencyConverterServlet");
        config = Config.getInstance();
        scheduler.scheduleAtFixedRate(this::updateRatesCache,0,30, TimeUnit.MINUTES);
    }

    private void updateRatesCache() {
        log.debug("preloading top 3 rates");
        loadRate("USD","UAH");
        loadRate("EUR","UAH");
        loadRate("USD","EUR");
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
            sendError(resp, "Incorrect amount format");
            return;
        }
        String cacheKey = fromCurrency + "_" + toCurrency;

        Double rate = rateCache.get(cacheKey);
        // if there is no such rate in cache load rate from service and save to cache
        if(rate == null){
            if (loadRate(fromCurrency, toCurrency)) {
                rate = rateCache.get(fromCurrency + "_" + toCurrency);
            } else {
                sendError(resp, "can not load rate from service for" + fromCurrency + "_" + toCurrency);
            }
        }

        if(rate!= null){
            double convertedAmount = rate * amount;
            log.debug("converted amount was calculated");

            ConversionResult conversionResultObj = new ConversionResult(convertedAmount, rate, fromCurrency, toCurrency);
            String jsonResult = gson.toJson(conversionResultObj);
            resp.getWriter().write(jsonResult);
        } else {
            log.error("cant load rate from cache and from service");
        }

    }

    private boolean loadRate(String fromCurrency, String toCurrency) {
        String response = null;
        try {
            response = callExchangeApi(fromCurrency, toCurrency);
            JsonObject jsonObject = JsonParser.parseString(response).getAsJsonObject();

            if("success".equals( jsonObject.get("result").getAsString())){
                Double rate = jsonObject.get("conversion_rate").getAsDouble();

                rateCache.put(fromCurrency + "_" + toCurrency, rate);
                log.info("conversion rate is loaded and saved to cache");
                return true;
            }
            return false;
        } catch (Exception e) {
           log.error("error while calling exchangeApi", e);
            return false;
        }
    }
    private String callExchangeApi(String fromCurrency, String toCurrency) throws Exception {
        String apiKey = config.getApiKey();
        String baseApiUrl = config.getApiBaseUrl();

        String apiUrl = baseApiUrl + apiKey + "/pair/" + fromCurrency + "/" + toCurrency;

        URL url = new URL(apiUrl);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");

        int responseCode = conn.getResponseCode();
        if (responseCode != 200) {
            throw new Exception("Invalid response code from exchangeApi:  " + responseCode + " for api: " + url);
        }
        try(BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(conn.getInputStream()))){
            String line;
            StringBuilder apiResponse = new StringBuilder();
            while ((line = bufferedReader.readLine()) != null){
                apiResponse.append(line);
            }
            return apiResponse.toString();
        }
    }

    private void sendError(HttpServletResponse response, String message) throws IOException{
        log.warn("sending error to client: {}", message);
        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        JsonObject error = new JsonObject();
        error.addProperty("error", message);
        response.getWriter().write(gson.toJson(error));
    }
}
