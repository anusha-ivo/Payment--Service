package com.ordermanagement.payment.service.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Configurable;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Controller;

@Configuration
public class SqlQueryProvider {
    @Autowired
    private Environment environment;

    public String getQuery(String key) {
        return environment.getProperty(key);
    }
}

