package com.example.healthcare_app;

import com.example.healthcare_app.utils.PasswordUtils;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class PasswordUtilsTest {
    @Test
    public void hashPassword_withSamePassword_returnsSameHash() {
        String firstHash = PasswordUtils.hashPassword("student123");
        String secondHash = PasswordUtils.hashPassword("student123");

        assertEquals(firstHash, secondHash);
    }

    @Test
    public void verifyPassword_withCorrectPassword_returnsTrue() {
        String hash = PasswordUtils.hashPassword("student123");

        assertTrue(PasswordUtils.verifyPassword("student123", hash));
    }

    @Test
    public void verifyPassword_withWrongPassword_returnsFalse() {
        String hash = PasswordUtils.hashPassword("student123");

        assertFalse(PasswordUtils.verifyPassword("wrong-password", hash));
    }

    @Test
    public void verifyPassword_withEmptyPasswordHash_returnsFalse() {
        assertFalse(PasswordUtils.verifyPassword("student123", ""));
    }
}
