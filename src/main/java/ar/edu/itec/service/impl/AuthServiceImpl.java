package ar.edu.itec.service.impl;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

import ar.edu.itec.model.entity.User;
import ar.edu.itec.repository.UserRepository;
import ar.edu.itec.service.AuthService;

public class AuthServiceImpl implements AuthService {

    public static final String ERROR_INVALID_CREDENTIALS = "INVALID_CREDENTIALS";
    public static final String ERROR_INACTIVE_USER = "INACTIVE_USER";

    private final UserRepository userRepository;
    private final SecureRandom secureRandom = new SecureRandom();

    private User activeSession;
    private String lastError;

    public AuthServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public User auth(String username, String password) {
        lastError = null;

        User user = userRepository.findByUsername(username);
        // Mensaje genérico: no se revela si falló el usuario o la contraseña.
        if (user == null || !verifyPassword(password, user.getPassword())) {
            lastError = ERROR_INVALID_CREDENTIALS;
            return null;
        }

        if (!user.isActive()) {
            lastError = ERROR_INACTIVE_USER;
            return null;
        }

        activeSession = user;
        return user;
    }

    @Override
    public String getLastError() {
        return lastError;
    }

    @Override
    public void closeSession() {
        activeSession = null;
    }

    /**
     * Genera un hash SHA-256 con salt por usuario.
     * Formato almacenado en password: "saltHex$hashHex".
     */
    public String hashPassword(String plainPassword) {
        String salt = generateSalt();
        return salt + "$" + sha256(salt + plainPassword);
    }

    private boolean verifyPassword(String plainPassword, String storedValue) {
        if (plainPassword == null || storedValue == null) {
            return false;
        }
        String[] parts = storedValue.split("\\$");
        if (parts.length != 2) {
            return false;
        }
        String salt = parts[0];
        String expectedHash = parts[1];
        String actualHash = sha256(salt + plainPassword);
        return constantTimeEquals(expectedHash, actualHash);
    }

    private String generateSalt() {
        byte[] saltBytes = new byte[16];
        secureRandom.nextBytes(saltBytes);
        return toHex(saltBytes);
    }

    private String sha256(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashed = digest.digest(value.getBytes(StandardCharsets.UTF_8));
            return toHex(hashed);
        } catch (NoSuchAlgorithmException e) {
            // SHA-256 está disponible en toda JVM estándar.
            throw new IllegalStateException("No se pudo inicializar el algoritmo de hash", e);
        }
    }

    private String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    // Comparación en tiempo constante para evitar filtrado por timing.
    private boolean constantTimeEquals(String a, String b) {
        if (a.length() != b.length()) {
            return false;
        }
        int result = 0;
        for (int i = 0; i < a.length(); i++) {
            result |= a.charAt(i) ^ b.charAt(i);
        }
        return result == 0;
    }
}
