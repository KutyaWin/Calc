package com.example.calculator.display;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LoggingResultDisplay implements ResultDisplay {
    private static final Logger log = LoggerFactory.getLogger(LoggingResultDisplay.class);

    @Override
    public void display(String text) {
        log.info("Результат вычисления: {}", text);
    }
}
