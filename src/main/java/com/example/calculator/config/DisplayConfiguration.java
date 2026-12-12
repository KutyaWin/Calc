package com.example.calculator.config;

import com.example.calculator.display.Lcd1602ResultDisplay;
import com.example.calculator.display.LoggingResultDisplay;
import com.example.calculator.display.ResultDisplay;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DisplayConfiguration {

    @Bean
    public ResultDisplay resultDisplay(
            @Value("${calculator.lcd.enabled:false}") boolean lcdEnabled,
            @Value("${calculator.lcd.rs-pin:11}") int rsPin,
            @Value("${calculator.lcd.enable-pin:10}") int enablePin,
            @Value("${calculator.lcd.data4-pin:6}") int data4Pin,
            @Value("${calculator.lcd.data5-pin:5}") int data5Pin,
            @Value("${calculator.lcd.data6-pin:4}") int data6Pin,
            @Value("${calculator.lcd.data7-pin:1}") int data7Pin) {
        if (lcdEnabled) {
            return new Lcd1602ResultDisplay(rsPin, enablePin, data4Pin, data5Pin, data6Pin, data7Pin);
        }
        return new LoggingResultDisplay();
    }
}
