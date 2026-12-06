package com.github.artemboldirew.lmska.bring.web.server;

import com.github.artemboldirew.lmska.bring.Environment;
import com.github.artemboldirew.lmska.bring.web.mapping.HandlerRegistry;
import com.github.artemboldirew.lmska.bring.web.servlet.DispatcherServlet;
import org.apache.catalina.Context;
import org.apache.catalina.LifecycleException;
import org.apache.catalina.LifecycleState;
import org.apache.catalina.connector.Connector;
import org.apache.catalina.startup.Tomcat;


public class TomcatServer {
    private static final int DEFAULT_PORT = 8080;
    private static final String SERVLET_NAME = "dispatcher";

    private final Tomcat tomcat = new Tomcat();
    private final Environment environment;

    public TomcatServer(Environment environment) {
        this.environment = environment;
    }

    public void start(HandlerRegistry registry) throws Exception {
        tomcat.setBaseDir("tomcat");
        tomcat.setPort(getPort());

        try {
            Connector connector = tomcat.getConnector();
            Context context = tomcat.addContext("", null);

            Tomcat.addServlet(context, SERVLET_NAME, new DispatcherServlet(registry)).setLoadOnStartup(1);
            context.addServletMapping("/", SERVLET_NAME);
            tomcat.start();

            if (!connector.getState().isAvailable() || !context.getState().isAvailable()) {
                throw new IllegalStateException("Failed to start web server");
            }

            Thread awaitThread = new Thread(tomcat.getServer()::await, "bring-web-await");
            awaitThread.setDaemon(false);
            awaitThread.start();

        } catch (Exception e) {
            try {
                stop();
            } catch (Exception stopException) {
                e.addSuppressed(stopException);
            }

            throw e;
        }
    }

    public void stop() throws LifecycleException {
        if (tomcat.getServer().getState() == LifecycleState.DESTROYED) {
            return;
        }

        try {
            tomcat.stop();
        } finally {
            tomcat.destroy();
        }
    }

    private int getPort() {
        String property = environment.getProperty("server.port");
        int port = property == null ? DEFAULT_PORT : Integer.parseInt(property.trim());

        if (port < 1 || port > 65535) {
            throw new IllegalArgumentException("Invalid HTTP port: " + port);
        }

        return port;
    }
}