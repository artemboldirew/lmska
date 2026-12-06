package com.github.artemboldirew.lmska.bring.web.json;

import com.github.artemboldirew.lmska.common.ParamConverters;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.*;
import java.util.regex.*;

public class JsonDeserializer {

    public static <T> T deserialize(String json, Class<T> type) {
        if (!type.isRecord()) throw new IllegalArgumentException("Expected a record DTO");
        Map<String, String> fields = new HashMap<>();

        for (String field : split(unwrap(json.trim(), '{', '}'))) {
            String[] pair = field.split(":", 2);
            if (pair.length != 2) throw new IllegalArgumentException("Expected field value");
            fields.put(readString(pair[0].trim()), pair[1].trim());
        }

        var components = type.getRecordComponents();
        Class<?>[] types = new Class<?>[components.length];
        Object[] values = new Object[components.length];

        for (int i = 0; i < components.length; i++) {
            var component = components[i];
            types[i] = component.getType();
            String value = fields.get(component.getName());

            values[i] = component.getGenericType() instanceof ParameterizedType listType
                    ? mapList(value, listType)
                    : mapValue(value, types[i]);
        }

        try {
            return type.getConstructor(types).newInstance(values);
        } catch (ReflectiveOperationException e) {
            throw new IllegalArgumentException("Cannot deserialize DTO", e);
        }
    }

    private static Object mapValue(String value, Type type) {
        if (value == null || value.equals("null")) return null;
        if (type == String.class || type == UUID.class) value = readString(value);
        return mapText(value, type);
    }

    public static Object mapText(String value, Type type) {
        var converter = type instanceof Class<?> clazz ? ParamConverters.BY_TYPE.get(clazz) : null;
        if (converter == null) throw new IllegalArgumentException("Unsupported type: " + type);
        return converter.apply(value);
    }

    private static List<?> mapList(String value, ParameterizedType type) {
        if (value == null || value.equals("null")) return null;
        Type elementType = type.getActualTypeArguments()[0];
        return split(unwrap(value, '[', ']')).stream()
                .map(element -> mapValue(element, elementType))
                .toList();
    }

    private static List<String> split(String text) {
        List<String> result = new ArrayList<>();
        boolean inString = false;
        boolean inList = false;
        int start = 0;
        if (text.isBlank()) return result;

        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (inString && c == '\\') {
                i++;
                continue;
            }
            if (c == '"') inString = !inString;
            if (inString) continue;
            if (c == '[') inList = true;
            if (c == ']') inList = false;
            if (c == ',' && !inList) {
                result.add(text.substring(start, i).trim());
                start = i + 1;
            }
        }

        if (inString || inList) throw new IllegalArgumentException("Unclosed JSON value");
        result.add(text.substring(start).trim());
        return result;
    }

    private static String unwrap(String value, char open, char close) {
        if (value.length() < 2 || value.charAt(0) != open || value.charAt(value.length() - 1) != close)
            throw new IllegalArgumentException("Invalid JSON value");
        return value.substring(1, value.length() - 1);
    }

    private static String readString(String value) {
        String text = unwrap(value, '"', '"');
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '\\') {
                if (++i == text.length()) throw new IllegalArgumentException("Invalid escape");
                c = text.charAt(i);
                if (c == 'u') {
                    if (i + 4 >= text.length()) throw new IllegalArgumentException("Invalid Unicode escape");
                    result.append((char) HexFormat.fromHexDigits(text, i + 1, i + 5));
                    i += 4;
                    continue;
                }
                c = switch (c) {
                    case 'n' -> '\n'; case 'r' -> '\r'; case 't' -> '\t';
                    case 'b' -> '\b'; case 'f' -> '\f';
                    case '"', '\\', '/' -> c;
                    default -> throw new IllegalArgumentException("Invalid escape");
                };
            } else if (c == '"' || c < 32) {
                throw new IllegalArgumentException("Invalid JSON string");
            }
            result.append(c);
        }
        return result.toString();
    }
}
