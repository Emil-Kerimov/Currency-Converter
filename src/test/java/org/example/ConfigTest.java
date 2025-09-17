package org.example;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ConfigTest {
    @Test
    @DisplayName("when try to get instance from 2 objects of Config result should be same")
    void testGetInstance_ReturnsSameResult(){
    Config config1 = Config.getInstance();
    Config config2 = Config.getInstance();

    assertSame(config1,config2, "Config should be a singleton");
}

    @Test
    @DisplayName("API key should be existing non-empty value")
    void testGetApiKey_ReturnsExpectedValue(){
        Config config = Config.getInstance();
        String apiKey = config.getApiKey();

        assertNotNull(apiKey, "API key should not be null");
        assertFalse(apiKey.isEmpty(), "API Key should not be empty");
    }

    @Test
    @DisplayName("Base api url should contains exchangerate-api.com")
    void testGetBaseAPI_ReturnsExpectedValue(){
        Config config = Config.getInstance();
        String baseUrl = config.getApiBaseUrl();

        assertNotNull(baseUrl, "base API should not be null");
        assertTrue(baseUrl.contains("exchangerate-api.com"), "base API shouuld contain exchangerate-api.com");
    }
}