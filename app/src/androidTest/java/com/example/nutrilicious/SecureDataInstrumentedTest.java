package com.example.nutrilicious;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class SecureDataInstrumentedTest {
    @Test public void encryptionRoundTripAndUniqueIv() {
        String first = SecureData.encrypt("private test record", "test");
        String second = SecureData.encrypt("private test record", "test");
        assertNotEquals(first, second);
        assertFalse(first.contains("private test record"));
        assertEquals("private test record", SecureData.decrypt(first, "test"));
        assertEquals("private test record", SecureData.decrypt(second, "test"));
    }
    @Test(expected = IllegalStateException.class)
    public void wrongContextRejected() {
        SecureData.decrypt(SecureData.encrypt("private test record", "test"), "other");
    }
    @Test(expected = IllegalStateException.class)
    public void tamperingRejected() {
        String[] parts = SecureData.encrypt("private test record", "test").split(":");
        byte[] payload = android.util.Base64.decode(parts[2], android.util.Base64.NO_WRAP);
        payload[0] ^= 1;
        SecureData.decrypt(parts[0] + ":" + parts[1] + ":" + android.util.Base64.encodeToString(payload, android.util.Base64.NO_WRAP), "test");
    }
}
