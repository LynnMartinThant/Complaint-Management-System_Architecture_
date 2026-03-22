package com.ABC.ABC_FComplaintWebapp.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordEncodingServiceTest {

    @Test
    void encodesAndVerifiesPassword() {
        PasswordEncodingService svc = new PasswordEncodingService();
        String raw = "CorrectHorseBatteryStaple!9";
        String encoded = svc.encodePassword(raw);
        assertNotNull(encoded);
        assertNotEquals(raw, encoded);
        assertTrue(svc.matches(raw, encoded));
        assertFalse(svc.matches("wrong", encoded));
    }
}
