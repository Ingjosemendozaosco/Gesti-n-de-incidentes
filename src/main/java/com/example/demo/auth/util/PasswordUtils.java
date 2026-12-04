package com.example.demo.auth.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Hash de contraseñas sin dependencias externas (SHA-256 + pepper fijo).
 * Suficiente para el entorno de demostración local.
 */
public final class PasswordUtils {

    /** Contraseña común de los usuarios de demostración. */
    public static final String DEMO_PASSWORD = "devdesk123";

    private static final String PEPPER = "devdesk::2026::";

    private PasswordUtils() {
    }

    public static String hash(String raw) {
        if (raw == null) {
            return null;
        }
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest((PEPPER + raw).getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(bytes.length * 2);
            for (byte b : bytes) {
                hex.append(Character.forDigit((b >> 4) & 0xF, 16));
                hex.append(Character.forDigit(b & 0xF, 16));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 no disponible en esta JVM", ex);
        }
    }

    public static boolean matches(String raw, String storedHash) {
        if (raw == null || storedHash == null || storedHash.isBlank()) {
            return false;
        }
        return storedHash.equalsIgnoreCase(hash(raw));
    }
}
