package common.extensions;

import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.BeforeTestExecutionCallback;
import org.junit.jupiter.api.extension.ExtensionContext;


public class TimingExtension implements BeforeTestExecutionCallback, AfterTestExecutionCallback {
    private static final ExtensionContext.Namespace TIMING =
            ExtensionContext.Namespace.create(TimingExtension.class);

    @Override
    public void beforeTestExecution(ExtensionContext context) {
        context.getStore(TIMING).put("startTime", System.nanoTime());
    }

    @Override
    public void afterTestExecution(ExtensionContext context) {
        long startTime = context.getStore(TIMING).remove("startTime", Long.class);
        long durationMs = (System.nanoTime() - startTime) / 1_000_000;

        System.out.printf("[%s] %s#%s — %d ms%n",
                Thread.currentThread().getName(),
                context.getRequiredTestClass().getSimpleName(),
                context.getDisplayName(), durationMs);
    }
}
