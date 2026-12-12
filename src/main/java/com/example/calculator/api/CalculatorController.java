package com.example.calculator.api;

import com.example.calculator.display.ResultDisplay;
import com.example.calculator.model.CalculationResult;
import com.example.calculator.service.CalculatorException;
import com.example.calculator.service.CalculatorService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CalculatorController {
    private final CalculatorService calculatorService;
    private final ResultDisplay resultDisplay;

    public CalculatorController(CalculatorService calculatorService, ResultDisplay resultDisplay) {
        this.calculatorService = calculatorService;
        this.resultDisplay = resultDisplay;
    }

    @PostMapping("/api/calculate")
    public CalculationResponse calculate(@RequestBody CalculationRequest request) {
        CalculationResult calculation = calculateInternal(request.num1(), request.operation(), request.num2());
        return CalculationResponse.from(calculation);
    }

    @GetMapping(value = "/calculate", produces = "text/plain;charset=UTF-8")
    public String calculateLegacy(@RequestParam(required = false) String num1,
                                  @RequestParam(required = false) String op,
                                  @RequestParam(required = false) String num2) {
        if (isBlank(num1) || isBlank(op) || isBlank(num2)) {
            return "Ошибка: Неверные параметры запроса";
        }

        try {
            CalculationResult calculation = calculateInternal(num1, op, num2);
            return "Результат: " + calculation.result();
        } catch (CalculatorException exception) {
            return "Ошибка: " + exception.getMessage();
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private CalculationResult calculateInternal(String num1, String operation, String num2) {
        CalculationResult calculation = calculatorService.calculate(num1, operation, num2);
        resultDisplay.display(calculation.result());
        return calculation;
    }
}
