package org.example;

import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

@Slf4j
public class Config {
    private static Config instance;
    private Properties properties;
    private Config(){
        log.debug("config initialization");
        properties = new Properties();

        try (InputStream is = getClass().getClassLoader().getResourceAsStream("config.properties")){
            if(is == null) throw new RuntimeException("cant find config.properties");
            properties.load(is);
            log.info("config loaded successfully");
        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to load config file");
        }
    }

    public static synchronized Config getInstance(){
        if(instance == null) {
            instance = new Config();
            log.debug("creating new instance");
        }
        return  instance;
    }
    public String getProperty(String key){
        return properties.getProperty(key);
    }

    public String getApiKey(){
        return getProperty("api.key");
    }

    public String getApiBaseUrl(){
        return getProperty("api.base.url");
    }
}
