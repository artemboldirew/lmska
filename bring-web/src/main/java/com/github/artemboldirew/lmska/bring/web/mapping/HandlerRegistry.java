package com.github.artemboldirew.lmska.bring.web.mapping;

import com.github.artemboldirew.lmska.bring.web.annotation.*;
import com.github.artemboldirew.lmska.common.ParamConverters;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.*;

public class HandlerRegistry {

    private Map<String, HandlerMethod> handlers = Map.of();

    public void initialize(Collection<?> beans) {
        Map<String, HandlerMethod> registered = new HashMap<>();

        for (Object bean : beans) {
            for (Method method : bean.getClass().getMethods()) {
                if (method.isBridge() || method.isSynthetic()) {
                    continue;
                }

                GET get = method.getAnnotation(GET.class);
                POST post = method.getAnnotation(POST.class);
                PATCH patch = method.getAnnotation(PATCH.class);
                PUT put = method.getAnnotation(PUT.class);
                DELETE delete = method.getAnnotation(DELETE.class);

                if (get != null) register(registered, "GET", get.value(), bean, method);
                if (post != null) register(registered, "POST", post.value(), bean, method);
                if (patch != null) register(registered, "PATCH", patch.value(), bean, method);
                if (put != null) register(registered, "PUT", put.value(), bean, method);
                if (delete != null) register(registered, "DELETE", delete.value(), bean, method);
            }
        }

        handlers = Map.copyOf(registered);
    }

    private void register(Map<String, HandlerMethod> registered, String httpMethod, String path, Object bean, Method method) {
        if (!path.startsWith("/") || path.contains("?") || path.contains("#") || path.chars().anyMatch(Character::isWhitespace)) {
            throw new IllegalArgumentException("Invalid path: " + path);
        }

        if (Modifier.isStatic(method.getModifiers()) || !method.canAccess(bean)) {
            throw new IllegalArgumentException("Handler must be an accessible non-static method: " + method);
        }

        validateParameters(method);

        String key = httpMethod + " " + path;
        HandlerMethod handler = new HandlerMethod(bean, method);

        if (registered.putIfAbsent(key, handler) != null) {
            throw new IllegalStateException("Endpoint is already registered: " + key);
        }
    }

    private void validateParameters(Method method) {
        Set<Class<?>> servletParameters = new HashSet<>();
        boolean hasBody = false;

        for (var parameter : method.getParameters()) {
            Class<?> type = parameter.getType();
            Body body = parameter.getAnnotation(Body.class);
            Param param = parameter.getAnnotation(Param.class);

            if (type == HttpServletRequest.class || type == HttpServletResponse.class) {
                if (body != null || param != null || !servletParameters.add(type)) {
                    throw new IllegalArgumentException("Invalid servlet parameter: " + method);
                }
            } else if (body != null && param == null) {
                if (hasBody || !type.isRecord() || !Modifier.isPublic(type.getModifiers())) {
                    throw new IllegalArgumentException("Expected one public record body: " + method);
                }
                hasBody = true;
            } else if (param != null && body == null) {
                if (param.value().isBlank() || !ParamConverters.BY_TYPE.containsKey(type)) {
                    throw new IllegalArgumentException("Invalid query parameter: " + method);
                }
            } else {
                throw new IllegalArgumentException("Unsupported handler parameter: " + method);
            }
        }
    }

    public HandlerMethod getHandler(String httpMethod, String path) {
        return handlers.get(httpMethod + " " + path);
    }

    public Set<String> getAllowedMethods(String path) {
        Set<String> methods = new TreeSet<>();

        for (String key : handlers.keySet()) {
            int separator = key.indexOf(' ');

            if (key.substring(separator + 1).equals(path)) {
                methods.add(key.substring(0, separator));
            }
        }

        return methods;
    }
}
