package com.github.artemboldirew.lmska.common;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;

import static java.util.Map.entry;

public final class ParamConverters {
    public static final Map<Class<?>, Function<String, ?>> BY_TYPE = Map.ofEntries(
            entry(String.class, Function.identity()),
            entry(UUID.class, UUID::fromString),
            entry(int.class, Integer::valueOf),
            entry(Integer.class, Integer::valueOf),
            entry(long.class, Long::valueOf),
            entry(Long.class, Long::valueOf),
            entry(double.class, ParamConverters::parseDouble),
            entry(Double.class, ParamConverters::parseDouble),
            entry(boolean.class, ParamConverters::parseBoolean),
            entry(Boolean.class, ParamConverters::parseBoolean),
            entry(BigDecimal.class, BigDecimal::new)
    );

    private ParamConverters() {
    }

    private static double parseDouble(String value) {
        double number = Double.parseDouble(value);
        if (!Double.isFinite(number)) throw new IllegalArgumentException("Expected a finite double");
        return number;
    }

    private static boolean parseBoolean(String value) {
        return switch (value) {
            case "true" -> true;
            case "false" -> false;
            default -> throw new IllegalArgumentException("Expected true or false");
        };
    }
}
