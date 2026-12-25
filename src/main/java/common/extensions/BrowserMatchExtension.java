package common.extensions;

import api.configs.Config;
import common.annotations.Browsers;
import org.junit.jupiter.api.extension.ConditionEvaluationResult;
import org.junit.jupiter.api.extension.ExecutionCondition;
import org.junit.jupiter.api.extension.ExtensionContext;

import java.util.Arrays;

public class BrowserMatchExtension implements ExecutionCondition {

    @Override
    public ConditionEvaluationResult evaluateExecutionCondition(ExtensionContext context) {
        Browsers annotation = context.getElement()
                .map(element -> element.getAnnotation(Browsers.class))
                .orElse(null);

        if (annotation == null) {
            return ConditionEvaluationResult.enabled("Нет ограничений по браузеру");
        }

        String browser = Config.getProperty("browser");
        boolean matches = Arrays.stream(annotation.value())
                .anyMatch(allowed -> allowed.equals(browser));

        return matches
                ? ConditionEvaluationResult.enabled("Поддерживаемый браузер: " + browser)
                : ConditionEvaluationResult.disabled("Браузер вне списка: " + browser);
    }

}
