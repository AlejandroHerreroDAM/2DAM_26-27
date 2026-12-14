package org.hospitalspringclient.common;

import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

@Component
public class Configuration {

    private final Environment environment;

    public Configuration(Environment environment) {
        this.environment = environment;
    }

    public String getProperty(String clave) {
        return switch (clave) {
            case "urlDB" -> environment.getProperty("spring.datasource.url");
            case "user_name" -> environment.getProperty("spring.datasource.username");
            case "password" -> environment.getProperty("spring.datasource.password");
            default -> environment.getProperty(clave);
        };
    }

}
