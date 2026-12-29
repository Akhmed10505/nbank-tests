package api.dao.comparison;

import java.util.Properties;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public class DaoComparisonConfigLoader {
    private final Map<String, DaoComparisonRule> rules = new HashMap<>();

    public DaoComparisonConfigLoader(String configFile) {
        try (InputStream input = getClass().getClassLoader()
                .getResourceAsStream(configFile)) {
            if (input == null) {
                throw new IllegalArgumentException("Config file not found: " + configFile);
            }

            Properties properties = new Properties();
            properties.load(input);

            for (String modelName : properties.stringPropertyNames()) {
                String[] rule = properties.getProperty(modelName).split(":", 2);
                Map<String, String> fieldMappings = new HashMap<>();

                for (String fieldMapping : rule[1].split(",")) {
                    String[] fields = fieldMapping.split("=", 2);
                    fieldMappings.put(fields[0].trim(), fields[1].trim());
                }

                rules.put(modelName, new DaoComparisonRule(rule[0].trim(), fieldMappings));
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load " + configFile, e);
        }
    }

    public DaoComparisonRule getRuleFor(Class<?> modelClass) {
        return rules.get(modelClass.getSimpleName());
    }

    public record DaoComparisonRule(String daoClassName, Map<String, String> fieldMappings) {
    }
}
