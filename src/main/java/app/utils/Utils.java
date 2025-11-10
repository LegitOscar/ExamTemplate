package app.utils;

import app.exceptions.ApiException; // ✅ Correct import
import com.fasterxml.jackson.core.util.DefaultPrettyPrinter;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import io.javalin.http.Context;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

/**
 * Utility class for common application helpers.
 * Handles property loading and JSON mapping.
 * Author: Thomas Hartmann (updated)
 */
public class Utils {

    /**
     * Read a property from a .properties file in resources.
     * @param propName the property name
     * @param resourceName the resource file name (e.g. "config.properties")
     * @return the trimmed property value
     */
    public static String getPropertyValue(String propName, String resourceName) {
        try (InputStream is = Utils.class.getClassLoader().getResourceAsStream(resourceName)) {
            if (is == null) {
                throw new ApiException(500, String.format("Resource '%s' not found on classpath.", resourceName));
            }

            Properties prop = new Properties();
            prop.load(is);

            String value = prop.getProperty(propName);
            if (value != null) {
                return value.trim();
            } else {
                throw new ApiException(500, String.format("Property '%s' not found in %s", propName, resourceName));
            }
        } catch (IOException ex) {
            throw new ApiException(500, String.format(
                    "Could not read property '%s' from %s. Did you remember to build with Maven?",
                    propName, resourceName));
        }
    }

    /**
     * Create a configured Jackson ObjectMapper for Javalin.
     */
    public ObjectMapper getObjectMapper() {
        ObjectMapper objectMapper = new ObjectMapper();

        // Ignore unknown fields from external API
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

        // Support Java time (OffsetDateTime etc.)
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        // Enable pretty JSON output
        objectMapper.enable(SerializationFeature.INDENT_OUTPUT);

        return objectMapper;
    }


    /**
     * Convert a message to JSON for consistent API responses.
     */
    public static String convertToJsonMessage(Context ctx, String property, String message) {
        Map<String, String> msgMap = new HashMap<>();
        msgMap.put(property, message);
        msgMap.put("status", String.valueOf(ctx.status()));
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            return objectMapper.writeValueAsString(msgMap);
        } catch (Exception e) {
            return "{\"error\": \"Could not convert message to JSON\"}";
        }
    }
}
