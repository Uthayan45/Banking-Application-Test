package com.banking.utils;

import java.util.Random;

public class RandomDataUtils {

    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
    private static final Random RANDOM = new Random();

    private RandomDataUtils() {
        // prevent instantiation
    }

    public static String getRandomString(int length) {

        if (length <= 0) {
            throw new IllegalArgumentException("Length must be greater than 0");
        }

        StringBuilder result = new StringBuilder(length);

        for (int i = 0; i < length; i++) {
            result.append(CHARACTERS.charAt(RANDOM.nextInt(CHARACTERS.length())));
        }

        return result.toString();
    }

    public static String getRandomNumber(int length) {

        if (length <= 0) {
            throw new IllegalArgumentException("Length must be greater than 0");
        }

        StringBuilder result = new StringBuilder(length);

        for (int i = 0; i < length; i++) {
            result.append(RANDOM.nextInt(10));
        }

        return result.toString();
    }

    public static int getRandomAmount(int min, int max) {

        if (min > max) {
            throw new IllegalArgumentException("Min cannot be greater than Max");
        }

        return RANDOM.nextInt((max - min) + 1) + min;
    }
}