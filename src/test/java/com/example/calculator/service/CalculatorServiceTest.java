package com.example.calculator.service;

import com.example.calculator.model.CalculationResult;
import com.example.calculator.model.NumeralSystem;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CalculatorServiceTest {
    private final CalculatorService calculatorService = new CalculatorService();

    @Test
    void addsArabicNumbers() {
        CalculationResult result = calculatorService.calculate("42", "+", "8");

        assertThat(result.result()).isEqualTo("50");
        assertThat(result.expression()).isEqualTo("42 + 8");
        assertThat(result.numeralSystem()).isEqualTo(NumeralSystem.ARABIC);
    }

    @Test
    void dividesArabicNumbersUsingIntegerDivision() {
        CalculationResult result = calculatorService.calculate("7", "/", "2");

        assertThat(result.result()).isEqualTo("3");
    }

    @Test
    void addsRomanNumbers() {
        CalculationResult result = calculatorService.calculate("XIV", "+", "V");

        assertThat(result.result()).isEqualTo("XIX");
        assertThat(result.expression()).isEqualTo("XIV + V");
        assertThat(result.numeralSystem()).isEqualTo(NumeralSystem.ROMAN);
    }

    @Test
    void acceptsLowercaseRomanNumbers() {
        CalculationResult result = calculatorService.calculate("xiv", "+", "v");

        assertThat(result.result()).isEqualTo("XIX");
    }

    @Test
    void supportsLargeCanonicalRomanNumbers() {
        CalculationResult result = calculatorService.calculate("MCMXCIV", "-", "CDXLIV");

        assertThat(result.result()).isEqualTo("MDL");
    }

    @Test
    void acceptsMultiplicationAndDivisionUnicodeSymbols() {
        assertThat(calculatorService.calculate("6", "×", "7").result()).isEqualTo("42");
        assertThat(calculatorService.calculate("42", "÷", "7").result()).isEqualTo("6");
    }

    @Test
    void rejectsMixedNumeralSystems() {
        assertThatThrownBy(() -> calculatorService.calculate("X", "+", "2"))
                .isInstanceOf(CalculatorException.class)
                .hasMessageContaining("арабские и римские");
    }

    @Test
    void rejectsNonCanonicalRomanNumber() {
        assertThatThrownBy(() -> calculatorService.calculate("IIII", "+", "I"))
                .isInstanceOf(CalculatorException.class)
                .hasMessageContaining("Некорректное римское число");
    }

    @Test
    void rejectsDivisionByZero() {
        assertThatThrownBy(() -> calculatorService.calculate("10", "/", "0"))
                .isInstanceOf(CalculatorException.class)
                .hasMessageContaining("Деление на ноль");
    }

    @Test
    void rejectsUnsupportedOperation() {
        assertThatThrownBy(() -> calculatorService.calculate("10", "^", "2"))
                .isInstanceOf(CalculatorException.class)
                .hasMessageContaining("Неподдерживаемая операция");
    }

    @Test
    void rejectsZeroRomanResult() {
        assertThatThrownBy(() -> calculatorService.calculate("X", "-", "X"))
                .isInstanceOf(CalculatorException.class)
                .hasMessageContaining("от 1 до 3999");
    }

    @Test
    void rejectsOverflow() {
        assertThatThrownBy(() -> calculatorService.calculate(String.valueOf(Long.MAX_VALUE), "+", "1"))
                .isInstanceOf(CalculatorException.class)
                .hasMessageContaining("диапазон");
    }

    @Test
    void rejectsDivisionOverflowAtLongBoundary() {
        assertThatThrownBy(() -> calculatorService.calculate(String.valueOf(Long.MIN_VALUE), "/", "-1"))
                .isInstanceOf(CalculatorException.class)
                .hasMessageContaining("диапазон");
    }

    @Test
    void rejectsEmptyInput() {
        assertThatThrownBy(() -> calculatorService.calculate(" ", "+", "1"))
                .isInstanceOf(CalculatorException.class)
                .hasMessageContaining("Введите первое число");
    }
}
