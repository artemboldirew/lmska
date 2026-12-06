package com.github.artemboldirew.lmska.bring.web;

import com.github.artemboldirew.lmska.bring.ApplicationContext;
import com.github.artemboldirew.lmska.bring.ContextInitializer;
import com.github.artemboldirew.lmska.bring.web.mapping.HandlerRegistry;
import com.github.artemboldirew.lmska.bring.web.server.TomcatServer;

public class WebContextInitializer implements ContextInitializer {

    @Override
    public void initialize(ApplicationContext context) {
        HandlerRegistry registry = new HandlerRegistry();
        registry.initialize(context.getBeans());

        TomcatServer server = new TomcatServer(context.getEnvironment());

        try {
            server.start(registry);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to start web server", e);
        }

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                server.stop();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }, "bring-web-shutdown"));
    }
}
