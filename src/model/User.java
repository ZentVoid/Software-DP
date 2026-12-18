package model;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class User {
    private final String id;
    private final String name;
    private final Role role;
    private final String passwordHash; // SHA-256 hex, null means "no password set"

    public User(String id, String name, Role role) {
        this(id, name, role, null);
    }

    public User(String id, String name, Role role, String password) {
        this.id = id;
        this.name = name;
        this.role = role;
        this.passwordHash = (password == null) ? null : hash(password);
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public Role getRole() { return role; }

    /** Returns true when the password matches (or when this user has no password set). */
    public boolean checkPassword(String rawPassword) {
        if (passwordHash == null) return true;
        return rawPassword != null && passwordHash.equals(hash(rawPassword));
    }

    private static String hash(String text) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(text.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }

    @Override
    public String toString() { return name + " (" + role + ")"; }
}