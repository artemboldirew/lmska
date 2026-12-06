package com.github.artemboldirew.lmska.bring.web.mapping;

import com.github.artemboldirew.lmska.bring.web.annotation.Body;
import com.github.artemboldirew.lmska.bring.web.annotation.Param;
import com.github.artemboldirew.lmska.bring.web.json.JsonDeserializer;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.lang.reflect.Method;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;

public record HandlerMethod(Object bean, Method method) {

    public Object invoke(HttpServletRequest request, HttpServletResponse response)
            throws ReflectiveOperationException, IOException {

        var parameters = method.getParameters();
        Object[] args = new Object[parameters.length];

        for (int i = 0; i < parameters.length; i++) {
            var parameter = parameters[i];
            Class<?> type = parameter.getType();

            if (type == HttpServletRequest.class) {
                args[i] = request;
            } else if (type == HttpServletResponse.class) {
                args[i] = response;
            } else if (parameter.isAnnotationPresent(Body.class)) {
                String json = request.getReader().lines().collect(Collectors.joining("\n"));
                args[i] = JsonDeserializer.deserialize(json, type);
            } else if (parameter.isAnnotationPresent(Param.class)) {
                String name = parameter.getAnnotation(Param.class).value();
                args[i] = JsonDeserializer.mapText(getQueryParameter(request, name), type);
            }
        }

        return method.invoke(bean, args);
    }

    private String getQueryParameter(HttpServletRequest request, String name) {
        String query = request.getQueryString();
        if (query != null) {
            for (String field : query.split("&")) {
                String[] pair = field.split("=", 2);
                if (URLDecoder.decode(pair[0], StandardCharsets.UTF_8).equals(name)) {
                    return pair.length == 2 ? URLDecoder.decode(pair[1], StandardCharsets.UTF_8) : "";
                }
            }
        }
        throw new IllegalArgumentException("Missing query parameter: " + name);
    }

    public boolean hasResponseParameter() {
        for (Class<?> parameter : method.getParameterTypes()) {
            if (parameter == HttpServletResponse.class) {
                return true;
            }
        }

        return false;
    }
}