package edu.javeriana.sso.sso.common;

import tools.jackson.databind.json.JsonMapper;

/** Los mensajes de RabbitMQ viajan como JSON en texto (independiente de la clase Java). Jackson 3 (Boot 4). */
public final class Json {
    private static final JsonMapper MAPPER = JsonMapper.builder().build();
    private Json() {}
    public static String aTexto(Object o) { return MAPPER.writeValueAsString(o); }
    public static <T> T deTexto(String json, Class<T> tipo) { return MAPPER.readValue(json, tipo); }
}
