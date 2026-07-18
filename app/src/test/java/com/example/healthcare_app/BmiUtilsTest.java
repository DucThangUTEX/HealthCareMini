package com.example.healthcare_app;

import com.example.healthcare_app.utils.BmiUtils;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class BmiUtilsTest {
    @Test
    public void calculateBmi_withValidWeightAndHeight_returnsExpectedValue() {
        double bmi = BmiUtils.calculateBmi(70, 175);

        assertEquals(22.86, bmi, 0.01);
    }

    @Test
    public void calculateBmi_withInvalidWeight_returnsZero() {
        assertEquals(0, BmiUtils.calculateBmi(0, 175), 0.0);
    }

    @Test
    public void calculateBmi_withInvalidHeight_returnsZero() {
        assertEquals(0, BmiUtils.calculateBmi(70, 0), 0.0);
    }

    @Test
    public void classifyBmi_below18Point5_returnsThin() {
        assertEquals("Gầy", BmiUtils.classifyBmi(18.4));
    }

    @Test
    public void classifyBmi_from18Point5ToBelow25_returnsNormal() {
        assertEquals("Bình thường", BmiUtils.classifyBmi(18.5));
        assertEquals("Bình thường", BmiUtils.classifyBmi(24.9));
    }

    @Test
    public void classifyBmi_from25ToBelow30_returnsOverweight() {
        assertEquals("Thừa cân", BmiUtils.classifyBmi(25));
        assertEquals("Thừa cân", BmiUtils.classifyBmi(29.9));
    }

    @Test
    public void classifyBmi_from30AndAbove_returnsObese() {
        assertEquals("Béo phì", BmiUtils.classifyBmi(30));
    }
}
