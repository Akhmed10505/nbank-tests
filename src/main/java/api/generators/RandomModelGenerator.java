package api.generators;

import com.github.curiousoddman.rgxgen.RgxGen;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Consumer;

public final class RandomModelGenerator {

    private RandomModelGenerator() {
    }

    public static <T> T generate(Class<T> modelClass) {
        return generate(modelClass, model -> {});
    }

    public static <T> T generate(Class<T> modelClass, Consumer<T> customizer) {
        try {
            Constructor<T> constructor = modelClass.getDeclaredConstructor();
            constructor.setAccessible(true);

            T model = constructor.newInstance();

            for (Field field : modelClass.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }

                field.setAccessible(true);

                GeneratingRule rule = field.getAnnotation(GeneratingRule.class);

                Object value = rule == null
                        ? generateValue(field.getType())
                        : generateFromRegex(rule.regex(), field.getType());

                field.set(model, value);
            }

            customizer.accept(model);
            return model;
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException(
                    "Не удалось сгенерировать модель "
                            + modelClass.getSimpleName(),
                    exception
            );
        }
    }

    private static Object generateValue(Class<?> fieldType) {
        if (fieldType == String.class) {
            return UUID.randomUUID().toString().replace("-", "");
        }
        if (fieldType == long.class || fieldType == Long.class) {
            return ThreadLocalRandom.current().nextLong(1, 1_000_000);
        }
        if (fieldType == int.class || fieldType == Integer.class) {
            return ThreadLocalRandom.current().nextInt(1, 1_000);
        }
        if (fieldType == double.class || fieldType == Double.class) {
            return ThreadLocalRandom.current().nextDouble(0.01, 1_000);
        }
        if (fieldType == boolean.class || fieldType == Boolean.class) {
            return ThreadLocalRandom.current().nextBoolean();
        }

        throw new IllegalArgumentException(
                "Нет генерации для типа " + fieldType.getSimpleName()
        );
    }

    private static Object generateFromRegex(String regex, Class<?> fieldType) {
        String value = RgxGen.parse(regex).generate();

        if (fieldType == String.class) {
            return value;
        }
        if (fieldType == int.class || fieldType == Integer.class) {
            return Integer.parseInt(value);
        }
        if (fieldType == long.class || fieldType == Long.class) {
            return Long.parseLong(value);
        }

        throw new IllegalArgumentException(
                "Нельзя применить regex к типу " + fieldType.getSimpleName()
        );
    }
}
