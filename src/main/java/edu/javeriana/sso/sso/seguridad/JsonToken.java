package edu.javeriana.sso.sso.seguridad;

import tools.jackson.databind.json.JsonMapper;

public final class JsonToken {
    private static final JsonMapper MAPPER = JsonMapper.builder().build();
    private JsonToken() {}
    public static String aTexto(Object o) { return MAPPER.writeValueAsString(o); }
    public static <T> T deTexto(String json, Class<T> tipo) { return MAPPER.readValue(json, tipo); }
}
