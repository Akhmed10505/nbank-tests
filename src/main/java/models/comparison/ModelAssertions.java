package models.comparison;

import org.assertj.core.api.AbstractAssert;

public class ModelAssertions extends AbstractAssert<ModelAssertions, Object> {
    public static ModelAssertions ModelAssertions;
    private final Object request;
    private final Object response;

    private ModelAssertions(Object request, Object response) {
        super(request, ModelAssertions.class);
        this.request = request;
        this.response = response;
    }

    public static ModelAssertions assertThatModels(
            Object request,
            Object response
    ) {
        return new ModelAssertions(request, response);
    }

    public ModelAssertions match() {
        ModelComparisonConfigLoader loader =
                new ModelComparisonConfigLoader("model-comparison.properties");

        ModelComparisonConfigLoader.ComparisonRule rule =
                loader.getRuleFor(request.getClass());

        if (rule == null) {
            failWithMessage(
                    "Для класса %s нет правила сравнения",
                    request.getClass().getSimpleName()
            );
        }

        if (!response.getClass().getSimpleName()
                .equals(rule.getResponseClassName())) {
            failWithMessage(
                    "Правило ожидает ответ %s, но получен %s",
                    rule.getResponseClassName(),
                    response.getClass().getSimpleName()
            );
        }

        ModelComparator.ComparisonResult result =
                ModelComparator.compareFields(
                        request,
                        response,
                        rule.getFieldMappings()
                );

        if (!result.isSuccess()) {
            failWithMessage("Сравнение моделей не прошло:\n%s", result);
        }

        return this;
    }
}
