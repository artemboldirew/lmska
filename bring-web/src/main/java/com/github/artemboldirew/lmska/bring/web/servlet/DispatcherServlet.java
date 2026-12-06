package com.github.artemboldirew.lmska.bring.web.servlet;

import com.github.artemboldirew.lmska.bring.web.json.JsonSerializer;
import com.github.artemboldirew.lmska.bring.web.mapping.HandlerMethod;
import com.github.artemboldirew.lmska.bring.web.mapping.HandlerRegistry;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;

public class DispatcherServlet extends HttpServlet {

    private final HandlerRegistry registry;

    public DispatcherServlet(HandlerRegistry registry) {
        this.registry = registry;
    }

    @Override
    protected void service(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String httpMethod = request.getMethod();
        String path = request.getRequestURI().substring(request.getContextPath().length());
        HandlerMethod handler = registry.getHandler(httpMethod, path);

        if (handler == null) {
            Set<String> allowedMethods = registry.getAllowedMethods(path);
            if (allowedMethods.isEmpty()) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
            } else {
                response.setHeader("Allow", String.join(", ", allowedMethods));
                response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            }
            return;
        }

        try {
            request.setCharacterEncoding(StandardCharsets.UTF_8.name());
            Object result;
            try {
                result = handler.invoke(request, response);
            } catch (IllegalArgumentException e) {
                if (!response.isCommitted()) {
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                }
                return;
            }

            if (handler.hasResponseParameter() || response.isCommitted()) {
                return;
            }

            if (result == null) {
                response.setStatus(HttpServletResponse.SC_NO_CONTENT);
                return;
            }

            String body;
            if (result instanceof List<?> list) {
                body = JsonSerializer.serializeList(list);
            } else if (result.getClass().isRecord()) {
                body = JsonSerializer.serialize(result);
            } else if (result instanceof String text) {
                response.setContentType("text/plain");
                response.setCharacterEncoding(StandardCharsets.UTF_8.name());
                response.getWriter().write(text);
                return;
            } else {
                body = JsonSerializer.serializeValue(result);
            }
            response.setContentType("application/json");
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            response.getWriter().write(body);
        } catch (ReflectiveOperationException | RuntimeException e) {
            Throwable cause = e instanceof InvocationTargetException invocation ? invocation.getCause() : e;
            log("Error processing " + httpMethod + " " + path, cause);

            if (!response.isCommitted()) {
                response.reset();
                response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            }
        }
    }
}