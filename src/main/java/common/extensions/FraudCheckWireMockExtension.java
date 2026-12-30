package common.extensions;

import com.github.tomakehurst.wiremock.WireMockServer;
import common.annotations.FraudCheckMock;
import common.mocks.FraudCheckStub;
import org.junit.jupiter.api.extension.*;

import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;

public class FraudCheckWireMockExtension  implements BeforeEachCallback, AfterEachCallback, ParameterResolver {

    private static final int PORT = 18080;
    private static final ExtensionContext.Namespace NAMESPACE = ExtensionContext.Namespace.create(FraudCheckWireMockExtension.class);

    @Override
    public void beforeEach(ExtensionContext context) {
        FraudCheckMock config = context.getRequiredTestMethod()
                .getAnnotation(FraudCheckMock.class);

        if (config == null) {
            throw new IllegalStateException("Укажи @FraudCheckMock над тестом");
        }

        WireMockServer server = new WireMockServer(options().port(PORT));
        FraudCheckStub stub = new FraudCheckStub(server);

        try {
            server.start();

            if (!config.decision().isBlank()) {
                stub.answer(config.decision(), false, false);
            }

            context.getStore(NAMESPACE).put(WireMockServer.class, server);
            context.getStore(NAMESPACE).put(FraudCheckStub.class, stub);
        } catch (RuntimeException | Error e) {
            server.stop();
            throw e;
        }
    }

    @Override
    public boolean supportsParameter(ParameterContext parameterContext, ExtensionContext extensionContext) {
        return parameterContext.getParameter().getType() == FraudCheckStub.class;
    }

    @Override
    public Object resolveParameter(ParameterContext parameterContext, ExtensionContext extensionContext) {
        return extensionContext.getStore(NAMESPACE)
                .get(FraudCheckStub.class, FraudCheckStub.class);
    }

    @Override
    public void afterEach(ExtensionContext context) {
        WireMockServer server = context.getStore(NAMESPACE)
                .remove(WireMockServer.class, WireMockServer.class);

        if (server != null) {
            server.stop();
        }
    }
}
