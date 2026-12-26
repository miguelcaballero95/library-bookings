package com.miguel.librarybookings.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class AppConfig {

    private Properties props;

    public AppConfig() {
        this.props = new Properties();
        try (InputStream in = getClass().getClassLoader().getResourceAsStream("application.properties")) {
            if (in == null) {
                throw new IllegalStateException("application.properties not found on classpath");
            }
            props.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Could not read application.properties", e);
        }
    }

    public String get(String key) {
        String value = props.getProperty(key);

        if (value == null) {
            throw new IllegalStateException(key + " is not configured");
        }

        return value;
    }
}
