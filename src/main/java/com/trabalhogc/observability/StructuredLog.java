package com.trabalhogc.observability;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Monta JSON e mascara campos pessoais antes de registrar. */
public final class StructuredLog {

    private static final List<String> SENSITIVE_KEYS = List.of(
            "cpf", "documento", "email", "telefone", "senha",
            "senhaatual", "novasenha", "chavepix", "pixkey");

    private StructuredLog() {
    }

    public static String asJson(Map<String, Object> fields) {
        Map<String, Object> masked = (Map<String, Object>) mask(fields);
        StringBuilder json = new StringBuilder("{");
        boolean first = true;
        for (Map.Entry<String, Object> entry : masked.entrySet()) {
            if (!first) {
                json.append(",");
            }
            first = false;
            json.append("\"").append(escape(entry.getKey())).append("\":");
            json.append(toJsonValue(entry.getValue()));
        }
        json.append("}");
        return json.toString();
    }

    public static Object mask(Object value) {
        if (value instanceof Map<?, ?> map) {
            Map<String, Object> result = new LinkedHashMap<>();
            map.forEach((key, child) -> {
                String name = String.valueOf(key);
                String normalized = name.toLowerCase().replace("-", "").replace("_", "");
                result.put(name, SENSITIVE_KEYS.contains(normalized)
                        ? "***MASCARADO_LGPD***"
                        : mask(child));
            });
            return result;
        }
        if (value instanceof List<?> list) {
            List<Object> result = new ArrayList<>();
            for (Object item : list) {
                result.add(mask(item));
            }
            return result;
        }
        return value;
    }

    private static String toJsonValue(Object value) {
        if (value == null) {
            return "null";
        }
        if (value instanceof Number || value instanceof Boolean) {
            return String.valueOf(value);
        }
        return "\"" + escape(String.valueOf(value)) + "\"";
    }

    private static String escape(String value) {
        return value.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}
