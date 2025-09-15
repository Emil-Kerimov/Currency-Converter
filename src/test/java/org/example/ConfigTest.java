package org.example;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ConfigTest {
    @Test
    void testGetInstance_ReturnsSameResult(){
    Config config1 = Config.getInstance();
    Config config2 = Config.getInstance();

    assertSame(config1,config2, "Config should be a singleton");
}

    @Test
    void testGetApiKey_ReturnsExpectedValue(){
        Config config = Config.getInstance();
        String apiKey = config.getApiKey();

        assertNotNull(apiKey, "API key should not be null");
        assertFalse(apiKey.isEmpty(), "API Key should not be empty");
    }

    @Test
    void testGetBaseAPI_ReturnsExpectedValue(){
        Config config = Config.getInstance();
        String baseUrl = config.getApiBaseUrl();

        assertNotNull(baseUrl, "base API should not be null");
        assertTrue(baseUrl.contains("exchangerate-api.com"), "base API shouuld contain exchangerate-api.com");
    }
}