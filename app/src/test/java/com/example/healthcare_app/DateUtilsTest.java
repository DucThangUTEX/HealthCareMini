package com.example.healthcare_app;

import com.example.healthcare_app.utils.DateUtils;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class DateUtilsTest {
    @Test
    public void isValidDate_withRealDate_returnsTrue() {
        assertTrue(DateUtils.isValidDate("2026-07-18"));
    }

    @Test
    public void isValidDate_withInvalidCalendarDate_returnsFalse() {
        assertFalse(DateUtils.isValidDate("2026-02-30"));
    }

    @Test
    public void isValidDate_withEmptyText_returnsFalse() {
        assertFalse(DateUtils.isValidDate(""));
    }

    @Test
    public void isValidDate_withNull_returnsFalse() {
        assertFalse(DateUtils.isValidDate(null));
    }

    @Test
    public void isValidDate_withLeapDay_returnsTrue() {
        assertTrue(DateUtils.isValidDate("2024-02-29"));
    }
}
