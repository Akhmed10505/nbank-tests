package api.models.comparison;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

public class ModelComparisonConfigLoader {
    private final Map<String, ComparisonRule> rules = new HashMap<>();

    public ModelComparisonConfigLoader(String configFile) {
        try (InputStream input = getClass()
                .getClassLoader()
                .getResourceAsStream(configFile)) {

            if (input == null) {
                throw new IllegalArgumentException(
                        "Файл сравнения не найден: " + configFile
                );
            }

            Properties properties = new Properties();
            properties.load(input);

            for (String key : properties.stringPropertyNames()) {
                String[] parts = properties.getProperty(key).split(":", 2);

                if (parts.length != 2) {
                    continue;
                }

                String responseClassName = parts[0].trim();
                String[] fieldPairs = parts[1].split(",");

                rules.put(
                        key.trim(),
                        new ComparisonRule(responseClassName, Arrays.asList(fieldPairs))
                );
            }
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Не удалось прочитать " + configFile,
                    exception
            );
        }
    }

    public ComparisonRule getRuleFor(Class<?> requestClass) {
        return rules.get(requestClass.getSimpleName());
    }

    public static class ComparisonRule {

        private final String responseClassName;
        private final Map<String, String> fieldMappings = new HashMap<>();

        public ComparisonRule(
                String responseClassName,
                Iterable<String> fieldPairs
        ) {
            this.responseClassName = responseClassName;

            for (String pair : fieldPairs) {
                String[] fields = pair.trim().split("=", 2);

                if (fields.length == 2) {
                    fieldMappings.put(fields[0].trim(), fields[1].trim());
                }
            }
        }

        public String getResponseClassName() {
            return responseClassName;
        }

        public Map<String, String> getFieldMappings() {
            return fieldMappings;
        }
    }
}
