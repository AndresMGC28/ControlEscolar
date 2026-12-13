package util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/** Utilidades de seguridad: las contraseñas se guardan como hash SHA-256. */
public final class Seguridad {

    private Seguridad() {}

    public static String sha256(String texto) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] h = md.digest(texto.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : h) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
