package com.example.calculator.api;

import com.example.calculator.model.CalculationResult;
import com.example.calculator.model.NumeralSystem;

public record CalculationResponse(String expression, String result, String numeralSystem) {

    public static CalculationResponse from(CalculationResult calculation) {
        String system = calculation.numeralSystem() == NumeralSystem.ROMAN ? "roman" : "arabic";
        return new CalculationResponse(calculation.expression(), calculation.result(), system);
    }
}
