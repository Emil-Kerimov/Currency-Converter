package org.example;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class Config {
    private static Config instance;
    private Properties properties;
    private Config(){
        properties = new Properties();

        try (InputStream is = getClass().getClassLoader().getResourceAsStream("config.properties")){
            if(is == null) throw new RuntimeException("cant find config.properties");
            properties.load(is);
        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to load config file");
        }
    }

    public static synchronized Config getInstance(){
        if(instance == null) instance = new Config();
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
