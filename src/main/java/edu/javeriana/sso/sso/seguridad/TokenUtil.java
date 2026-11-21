package edu.javeriana.sso.sso.seguridad;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.Optional;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/** Token sin estado: base64url(json).base64url(HMAC-SHA256). Cualquier instancia de SSO lo valida con el secreto compartido. */
public final class TokenUtil {
    private static final Base64.Encoder ENC = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder DEC = Base64.getUrlDecoder();

    private TokenUtil() {}

    public static String firmar(Claims claims, String secreto) {
        String payload = ENC.encodeToString(JsonToken.aTexto(claims).getBytes(StandardCharsets.UTF_8));
        return payload + "." + ENC.encodeToString(hmac(payload, secreto));
    }

    public static Optional<Claims> verificar(String token, String secreto) {
        try {
            int punto = token.indexOf('.');
            if (punto < 0) return Optional.empty();
            String payload = token.substring(0, punto);
            byte[] firma = DEC.decode(token.substring(punto + 1));
            if (!MessageDigest.isEqual(firma, hmac(payload, secreto))) return Optional.empty();
            Claims c = JsonToken.deTexto(new String(DEC.decode(payload), StandardCharsets.UTF_8), Claims.class);
            return c.exp() > Instant.now().getEpochSecond() ? Optional.of(c) : Optional.empty();
        } catch (RuntimeException e) {
            return Optional.empty();
        }
    }

    private static byte[] hmac(String datos, String secreto) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secreto.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return mac.doFinal(datos.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
