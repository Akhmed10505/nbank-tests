package api.models.comparison;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class ModelComparator {
    private ModelComparator() {
    }

    public static ComparisonResult compareFields(
            Object request,
            Object response,
            Map<String, String> fieldMappings
    ) {
        List<Mismatch> mismatches = new ArrayList<>();

        for (Map.Entry<String, String> mapping : fieldMappings.entrySet()) {
            String requestField = mapping.getKey();
            String responseField = mapping.getValue();

            Object requestValue = getFieldValue(request, requestField);
            Object responseValue = getFieldValue(response, responseField);

            if (!Objects.equals(requestValue, responseValue)) {
                mismatches.add(new Mismatch(
                        requestField + " -> " + responseField,
                        requestValue,
                        responseValue
                ));
            }
        }

        return new ComparisonResult(mismatches);
    }

    private static Object getFieldValue(Object object, String fieldName) {
        Class<?> currentClass = object.getClass();

        while (currentClass != null) {
            try {
                Field field = currentClass.getDeclaredField(fieldName);
                field.setAccessible(true);
                return field.get(object);
            } catch (NoSuchFieldException exception) {
                currentClass = currentClass.getSuperclass();
            } catch (IllegalAccessException exception) {
                throw new IllegalStateException(
                        "Нельзя прочитать поле " + fieldName,
                        exception
                );
            }
        }

        throw new IllegalArgumentException(
                "Поле " + fieldName + " не найдено в " + object.getClass().getName()
        );
    }

    public static class ComparisonResult {

        private final List<Mismatch> mismatches;

        public ComparisonResult(List<Mismatch> mismatches) {
            this.mismatches = mismatches;
        }

        public boolean isSuccess() {
            return mismatches.isEmpty();
        }

        @Override
        public String toString() {
            if (isSuccess()) {
                return "Все выбранные поля совпадают.";
            }

            StringBuilder message = new StringBuilder(
                    "Есть несовпадения полей:\n"
            );

            for (Mismatch mismatch : mismatches) {
                message.append("- ")
                        .append(mismatch.fieldName())
                        .append(": ожидалось ")
                        .append(mismatch.expected())
                        .append(", получено ")
                        .append(mismatch.actual())
                        .append('\n');
            }

            return message.toString();
        }
    }

    public record Mismatch(String fieldName, Object expected, Object actual) {
    }
}
