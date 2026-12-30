package api.dao.comparison;

import java.lang.reflect.Field;
import java.util.Objects;

public class DaoComparator {
    private final DaoComparisonConfigLoader configLoader =
            new DaoComparisonConfigLoader("dao-comparison.properties");

    public void compare(Object apiModel, Object daoModel) {
        var rule = configLoader.getRuleFor(apiModel.getClass());

        if (rule == null) {
            throw new IllegalStateException(
                    "No comparison rule for " + apiModel.getClass().getSimpleName());
        }

        if (!daoModel.getClass().getSimpleName().equals(rule.daoClassName())) {
            throw new AssertionError("Expected DAO class " + rule.daoClassName());
        }

        for (var mapping : rule.fieldMappings().entrySet()) {
            Object apiValue = getFieldValue(apiModel, mapping.getKey());
            Object daoValue = getFieldValue(daoModel, mapping.getValue());

            if (!Objects.equals(apiValue, daoValue)) {
                throw new AssertionError("Field %s: API=%s, DB=%s"
                        .formatted(mapping.getKey(), apiValue, daoValue));
            }
        }
    }

    private Object getFieldValue(Object model, String fieldName) {
        try {
            Field field = model.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            return field.get(model);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot read field " + fieldName, e);
        }
    }
}
