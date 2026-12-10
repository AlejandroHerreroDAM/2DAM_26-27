package common;

import jakarta.ejb.Singleton;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

@Singleton
public class Configuration {
    private Properties p;

    private Configuration() {
        Path p1 = Paths.get("src/main/resources/mysql-properties.xml");
        p= new Properties();
        InputStream propertiesStream;
        try {
            propertiesStream = Files.newInputStream(p1);
            p.loadFromXML(propertiesStream);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public String getProperty(String clave) {
        if ("user_name".equals(clave)) {
            return requiredEnvironmentVariable("HOSPITAL_DB_USER");
        }
        if ("password".equals(clave)) {
            return requiredEnvironmentVariable("HOSPITAL_DB_PASSWORD");
        }
        return p.getProperty(clave);
    }

    private String requiredEnvironmentVariable(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Environment variable " + name + " must be set");
        }
        return value;
    }

}
