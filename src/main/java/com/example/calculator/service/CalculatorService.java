package com.example.calculator.service;

import com.example.calculator.model.CalculationResult;
import com.example.calculator.model.NumeralSystem;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class CalculatorService {

    public CalculationResult calculate(String firstOperand, String operation, String secondOperand) {
        String firstInput = requireValue(firstOperand, "первое число");
        String secondInput = requireValue(secondOperand, "второе число");
        String normalizedOperation = normalizeOperation(operation);

        NumeralSystem firstSystem = detectNumeralSystem(firstInput);
        NumeralSystem secondSystem = detectNumeralSystem(secondInput);
        if (firstSystem != secondSystem) {
            throw new CalculatorException("Нельзя использовать арабские и римские числа в одном выражении");
        }

        long firstNumber = parseNumber(firstInput, firstSystem);
        long secondNumber = parseNumber(secondInput, secondSystem);
        long result = calculateResult(firstNumber, normalizedOperation, secondNumber);

        String normalizedFirst = formatInput(firstNumber, firstSystem);
        String normalizedSecond = formatInput(secondNumber, firstSystem);
        String formattedResult = formatResult(result, firstSystem);
        String expression = normalizedFirst + " " + normalizedOperation + " " + normalizedSecond;

        return new CalculationResult(expression, formattedResult, firstSystem);
    }

    private String requireValue(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new CalculatorException("Введите " + label);
        }
        return value.trim();
    }

    private NumeralSystem detectNumeralSystem(String value) {
        if (RomanNumerals.looksRoman(value)) {
            return NumeralSystem.ROMAN;
        }
        if (value.matches("[+-]?\\d+")) {
            return NumeralSystem.ARABIC;
        }
        throw new CalculatorException("Некорректное число: " + value);
    }

    private long parseNumber(String value, NumeralSystem numeralSystem) {
        if (numeralSystem == NumeralSystem.ROMAN) {
            return RomanNumerals.parse(value);
        }
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException exception) {
            throw new CalculatorException("Число выходит за допустимый диапазон: " + value);
        }
    }

    private String normalizeOperation(String operation) {
        if (operation == null || operation.isBlank()) {
            throw new CalculatorException("Выберите операцию");
        }

        return switch (operation.trim().toLowerCase(Locale.ROOT)) {
            case "+" -> "+";
            case "-" -> "-";
            case "*", "x", "×" -> "*";
            case "/", "÷" -> "/";
            default -> throw new CalculatorException("Неподдерживаемая операция: " + operation);
        };
    }

    private long calculateResult(long firstNumber, String operation, long secondNumber) {
        try {
            return switch (operation) {
                case "+" -> Math.addExact(firstNumber, secondNumber);
                case "-" -> Math.subtractExact(firstNumber, secondNumber);
                case "*" -> Math.multiplyExact(firstNumber, secondNumber);
                case "/" -> {
                    if (secondNumber == 0) {
                        throw new CalculatorException("Деление на ноль невозможно");
                    }
                    if (firstNumber == Long.MIN_VALUE && secondNumber == -1) {
                        throw new ArithmeticException("Деление выходит за допустимый диапазон");
                    }
                    yield firstNumber / secondNumber;
                }
                default -> throw new CalculatorException("Неподдерживаемая операция: " + operation);
            };
        } catch (ArithmeticException exception) {
            throw new CalculatorException("Результат выходит за допустимый диапазон");
        }
    }

    private String formatInput(long number, NumeralSystem numeralSystem) {
        if (numeralSystem == NumeralSystem.ROMAN) {
            return RomanNumerals.toRoman(Math.toIntExact(number));
        }
        return String.valueOf(number);
    }

    private String formatResult(long result, NumeralSystem numeralSystem) {
        if (numeralSystem == NumeralSystem.ROMAN) {
            if (result < 1 || result > 3999) {
                throw new CalculatorException("В римской системе результат должен быть от 1 до 3999");
            }
            return RomanNumerals.toRoman((int) result);
        }
        return String.valueOf(result);
    }
}
