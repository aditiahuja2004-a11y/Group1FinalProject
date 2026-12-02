package com.example.nutrilicious;

import org.junit.Test;
import static org.junit.Assert.*;

public class PasswordHasherTest {
    @Test public void passwordVerificationAndRandomSalt() {
        String first = PasswordHasher.hash("TestPassword123!");
        String second = PasswordHasher.hash("TestPassword123!");
        assertNotEquals(first, second);
        assertTrue(PasswordHasher.verify("TestPassword123!", first));
        assertTrue(PasswordHasher.verify("TestPassword123!", second));
        assertFalse(PasswordHasher.verify("WrongPassword123!", first));
        assertFalse(PasswordHasher.verify("TestPassword123!", first + "x"));
        assertFalse(PasswordHasher.verify("TestPassword123!", null));
    }
    @Test public void knownArgon2idVector() {
        String expected = "argon2id$v=19$m=19456,t=2,p=1$87c605302e8256110fb8a52b7cb3fd9d$da4f1518887f6dc64af95542906fd0decccd8eaa1c0abe143c9fee848a6d62cc";
        assertTrue(PasswordHasher.verify("TestPassword123!", expected));
    }
}
