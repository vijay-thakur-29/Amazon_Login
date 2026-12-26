package com.automation.utils;

import java.io.InputStream;
import java.util.Properties;

public class ConfigReader {

    private static Properties props = new Properties();

    static {
        try {
            InputStream input = ConfigReader.class.getClassLoader().getResourceAsStream("config.properties");
            if (input != null) {
                props.load(input);
            }
        } catch (Exception e) {
            System.out.println("config.properties nahi mili: " + e.getMessage());
        }
    }

    private ConfigReader() {
    }

    public static String get(String key) {
        // 1. Pehle -D wali command
        String value = System.getProperty(key);
        // 2. Phir environment variable
        if (value == null || value.isBlank()) {
            value = System.getenv(key);
        }
        // 3. Phir config.properties file
        if (value == null || value.isBlank()) {
            value = props.getProperty(key);
        }
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}