package com.example.nutrilicious;

import org.bouncycastle.crypto.generators.Argon2BytesGenerator;
import org.bouncycastle.crypto.params.Argon2Parameters;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;

/** One-way password verifier; no encryption key or recoverable password. */
public final class PasswordHasher {
    private static final int MEMORY_KIB = 19456, ITERATIONS = 2, LANES = 1;
    private static final String PREFIX = "argon2id$v=19$m=19456,t=2,p=1$";
    private static final SecureRandom RANDOM = new SecureRandom();
    private PasswordHasher() {}

    public static String hash(String password) {
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        byte[] result = derive(password, salt);
        try { return PREFIX + hex(salt) + "$" + hex(result); }
        finally { Arrays.fill(result, (byte) 0); }
    }

    public static boolean verify(String password, String stored) {
        if (stored == null || !stored.startsWith(PREFIX)) return false;
        String[] parts = stored.substring(PREFIX.length()).split("\\$", -1);
        if (parts.length != 2 || parts[0].length() != 32 || parts[1].length() != 64) return false;
        try {
            byte[] expected = unhex(parts[1]);
            byte[] actual = derive(password, unhex(parts[0]));
            try { return MessageDigest.isEqual(expected, actual); }
            finally { Arrays.fill(actual, (byte) 0); }
        } catch (IllegalArgumentException e) { return false; }
    }

    private static byte[] derive(String password, byte[] salt) {
        char[] chars = password.toCharArray();
        byte[] output = new byte[32];
        try {
            Argon2Parameters parameters = new Argon2Parameters.Builder(Argon2Parameters.ARGON2_id)
                    .withVersion(Argon2Parameters.ARGON2_VERSION_13)
                    .withMemoryAsKB(MEMORY_KIB).withIterations(ITERATIONS)
                    .withParallelism(LANES).withSalt(salt).build();
            Argon2BytesGenerator generator = new Argon2BytesGenerator();
            generator.init(parameters);
            generator.generateBytes(chars, output);
            return output;
        } finally { Arrays.fill(chars, '\0'); }
    }

    static boolean acceptable(String password) {
        if (password.length() < 8 || password.length() > 256) return false;
        boolean lower = false, upper = false, digit = false;
        for (char c : password.toCharArray()) {
            lower |= Character.isLowerCase(c); upper |= Character.isUpperCase(c);
            digit |= Character.isDigit(c);
        }
        return lower && upper && digit;
    }

    private static String hex(byte[] bytes) {
        StringBuilder result = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) { result.append(Character.forDigit((b & 255) >>> 4, 16)); result.append(Character.forDigit(b & 15, 16)); }
        return result.toString();
    }
    private static byte[] unhex(String text) {
        byte[] bytes = new byte[text.length() / 2];
        for (int i = 0; i < bytes.length; i++) {
            int hi = Character.digit(text.charAt(i * 2), 16), lo = Character.digit(text.charAt(i * 2 + 1), 16);
            if (hi < 0 || lo < 0) throw new IllegalArgumentException("Invalid hex");
            bytes[i] = (byte) ((hi << 4) | lo);
        }
        return bytes;
    }
}
