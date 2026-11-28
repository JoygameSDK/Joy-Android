package com.sdklab.demo;

import static org.junit.Assert.assertEquals;

import android.util.Log;

import com.joysdk.libs.DateValidator;

import org.junit.Test;

public class DateValidatorTest {
    @Test
    public void addition_isCorrect() {
        String date = "2021-10-14";
        if(!DateValidator.isValidDate(date)) {
            Log.d("Test Date", "Loi");
        } else {
            Log.d("Test Date", "ko Loi");
        }
        assertEquals(4, 2 + 2);
    }
}
