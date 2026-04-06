package com.library.util;

import org.springframework.stereotype.Component;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

@Component
public class PasswordEncoder {

    private static final int SALT_LENGTH = 16;

    public String encode(String rawPassword) {
        byte[] salt = generateSalt();
        byte[] hashed = hash(rawPassword, salt);
        return Base64.getEncoder().encodeToString(salt) + ":" + Base64.getEncoder().encodeToString(hashed);
    }

    public boolean matches(String rawPassword, String encodedPassword) {
        String[] parts = encodedPassword.split(":");
        if (parts.length != 2) {
            return false;
        }
        byte[] salt = Base64.getDecoder().decode(parts[0]);
        byte[] hashed = Base64.getDecoder().decode(parts[1]);
        byte[] newHashed = hash(rawPassword, salt);
        return MessageDigest.isEqual(hashed, newHashed);
    }

    private byte[] generateSalt() {
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[SALT_LENGTH];
        random.nextBytes(salt);
        return salt;
    }

    private byte[] hash(String password, byte[] salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt);
            for (int i = 0; i < 3; i++) {
                md.update(password.getBytes());
                md.update(salt);
            }
            return md.digest();
        } catch (Exception e) {
            throw new RuntimeException("密码加密失败", e);
        }
    }
}
