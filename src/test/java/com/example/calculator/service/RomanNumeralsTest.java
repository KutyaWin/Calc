package com.example.calculator.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RomanNumeralsTest {

    @ParameterizedTest
    @CsvSource({
            "I, 1",
            "IV, 4",
            "IX, 9",
            "XIX, 19",
            "XL, 40",
            "XC, 90",
            "CD, 400",
            "CM, 900",
            "MCMXCIV, 1994",
            "MMMCMXCIX, 3999"
    })
    void parsesCanonicalRomanNumbers(String roman, int expected) {
        assertThat(RomanNumerals.parse(roman)).isEqualTo(expected);
    }

    @ParameterizedTest
    @CsvSource({
            "1, I",
            "4, IV",
            "19, XIX",
            "1994, MCMXCIV",
            "3999, MMMCMXCIX"
    })
    void formatsCanonicalRomanNumbers(int number, String expected) {
        assertThat(RomanNumerals.toRoman(number)).isEqualTo(expected);
    }

    @ParameterizedTest
    @ValueSource(strings = {"IIII", "VV", "IC", "MMMM", "ABC"})
    void rejectsInvalidRomanNumbers(String value) {
        assertThatThrownBy(() -> RomanNumerals.parse(value))
                .isInstanceOf(CalculatorException.class);
    }

    @Test
    void rejectsZeroWhenFormatting() {
        assertThatThrownBy(() -> RomanNumerals.toRoman(0))
                .isInstanceOf(CalculatorException.class)
                .hasMessageContaining("от 1 до 3999");
    }
}
