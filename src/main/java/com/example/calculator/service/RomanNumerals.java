package com.example.calculator.service;

import java.util.List;
import java.util.Locale;

public final class RomanNumerals {
    private static final int MIN_VALUE = 1;
    private static final int MAX_VALUE = 3999;

    private static final List<RomanValue> VALUES = List.of(
            new RomanValue("M", 1000),
            new RomanValue("CM", 900),
            new RomanValue("D", 500),
            new RomanValue("CD", 400),
            new RomanValue("C", 100),
            new RomanValue("XC", 90),
            new RomanValue("L", 50),
            new RomanValue("XL", 40),
            new RomanValue("X", 10),
            new RomanValue("IX", 9),
            new RomanValue("V", 5),
            new RomanValue("IV", 4),
            new RomanValue("I", 1)
    );

    private RomanNumerals() {
    }

    public static boolean looksRoman(String value) {
        return value != null && value.trim().toUpperCase(Locale.ROOT).matches("[IVXLCDM]+");
    }

    public static int parse(String value) {
        if (value == null || value.isBlank()) {
            throw new CalculatorException("Введите римское число");
        }

        String roman = normalize(value);
        if (!roman.matches("[IVXLCDM]+")) {
            throw new CalculatorException("Некорректное римское число: " + value);
        }

        int result = 0;
        int previous = 0;
        for (int index = roman.length() - 1; index >= 0; index--) {
            int current = charValue(roman.charAt(index));
            if (current < previous) {
                result -= current;
            } else {
                result += current;
            }
            previous = current;
        }

        if (result < MIN_VALUE || result > MAX_VALUE || !toRoman(result).equals(roman)) {
            throw new CalculatorException("Некорректное римское число: " + value);
        }
        return result;
    }

    public static String toRoman(int number) {
        if (number < MIN_VALUE || number > MAX_VALUE) {
            throw new CalculatorException("В римской системе результат должен быть от 1 до 3999");
        }

        StringBuilder result = new StringBuilder();
        int remainder = number;
        for (RomanValue value : VALUES) {
            while (remainder >= value.value()) {
                result.append(value.symbol());
                remainder -= value.value();
            }
        }
        return result.toString();
    }

    public static String normalize(String value) {
        return value.trim().toUpperCase(Locale.ROOT);
    }

    private static int charValue(char symbol) {
        return switch (symbol) {
            case 'I' -> 1;
            case 'V' -> 5;
            case 'X' -> 10;
            case 'L' -> 50;
            case 'C' -> 100;
            case 'D' -> 500;
            case 'M' -> 1000;
            default -> throw new CalculatorException("Некорректный символ римского числа: " + symbol);
        };
    }

    private record RomanValue(String symbol, int value) {
    }
}
