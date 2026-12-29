package common.extensions;

import common.annotations.APIVersion;
import org.junit.jupiter.api.extension.ConditionEvaluationResult;
import org.junit.jupiter.api.extension.ExecutionCondition;
import org.junit.jupiter.api.extension.ExtensionConfigurationException;
import org.junit.jupiter.api.extension.ExtensionContext;

public class APIVersionExtension implements ExecutionCondition {
    @Override
    public ConditionEvaluationResult evaluateExecutionCondition(ExtensionContext context) {
        APIVersion annotation = context.getElement()
                .map(element -> element.getAnnotation(APIVersion.class))
                .orElse(null);

        if (annotation == null) {
            return ConditionEvaluationResult.enabled("No API version specified");
        }

        String activeVersion = System.getProperty("nbank.api.version");
        if (activeVersion == null || activeVersion.isBlank()) {
            throw new ExtensionConfigurationException(
                    "Specify the Docker image tag via -Dnbank.api.version");
        }

        if (annotation.value().equals(activeVersion)) {
            return ConditionEvaluationResult.enabled("API version matches " + activeVersion);
        }

        return ConditionEvaluationResult.disabled(
                "Requires " + annotation.value() + ", active version is " + activeVersion);
    }
}
