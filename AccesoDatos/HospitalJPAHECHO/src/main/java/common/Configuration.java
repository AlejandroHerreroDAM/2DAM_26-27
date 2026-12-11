package common;

import jakarta.inject.Singleton;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

@Singleton
public class Configuration {
    private final Properties p;

    public Configuration() {
        p = new Properties();
        try (InputStream propertiesStream = Configuration.class.getResourceAsStream("/mysql-properties.xml")) {
            if (propertiesStream == null) {
                throw new IllegalStateException("mysql-properties.xml was not found on the classpath.");
            }
            p.loadFromXML(propertiesStream);
        } catch (IOException e) {
            throw new IllegalStateException("Could not load database configuration.", e);
        }
    }

    public String getProperty(String clave) {
        return p.getProperty(clave);
    }

}
