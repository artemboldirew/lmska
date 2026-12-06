package com.github.artemboldirew.lmska.bring.web.json;

import java.lang.reflect.Array;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

public class JsonSerializer {

    public static String serialize(Object dto) {
        if (dto == null) return "null";
        if (!dto.getClass().isRecord()) throw new IllegalArgumentException("Expected a record DTO");
        StringJoiner json = new StringJoiner(",", "{", "}");
        try {
            for (var component : dto.getClass().getRecordComponents()) {
                Object value = component.getAccessor().invoke(dto);
                String field = value instanceof List<?> list
                        ? list.stream().map(JsonSerializer::serializeValue)
                        .collect(Collectors.joining(",", "[", "]"))
                        : serializeValue(value);
                json.add(quote(component.getName()) + ":" + field);
            }
        } catch (ReflectiveOperationException e) {
            throw new IllegalArgumentException("Cannot serialize DTO", e);
        }
        return json.toString();
    }

    public static String serializeList(List<?> dtos) {
        return dtos.stream().map(JsonSerializer::serialize)
                .collect(Collectors.joining(",", "[", "]"));
    }

    public static String serializeValue(Object value) {
        if (value == null) return "null";
        if (value instanceof String || value instanceof UUID) return quote(value.toString());
        if (value instanceof Integer || value instanceof Long || value instanceof Boolean
                || value instanceof BigDecimal) return value.toString();
        if (value instanceof Double number && Double.isFinite(number)) return number.toString();
        throw new IllegalArgumentException("Unsupported JSON value: " + value.getClass());
    }

    private static String quote(String value) {
        StringBuilder json = new StringBuilder("\"");
        for (char c : value.toCharArray()) {
            if (c == '"' || c == '\\') json.append('\\').append(c);
            else if (c < 32) json.append("\\u%04x".formatted((int) c));
            else json.append(c);
        }
        return json.append('"').toString();
    }
}