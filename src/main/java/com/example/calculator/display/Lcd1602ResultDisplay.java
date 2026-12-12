package com.example.calculator.display;

import com.pi4j.io.gpio.GpioFactory;
import com.pi4j.wiringpi.Lcd;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Lcd1602ResultDisplay implements ResultDisplay {
    private static final Logger log = LoggerFactory.getLogger(Lcd1602ResultDisplay.class);
    private static final int LINE_LENGTH = 16;

    private final int lcdHandle;

    public Lcd1602ResultDisplay(int rsPin, int enablePin, int data4Pin, int data5Pin, int data6Pin, int data7Pin) {
        int handle = -1;
        try {
            GpioFactory.getInstance();
            handle = Lcd.lcdInit(2, 16, 4,
                    rsPin,
                    enablePin,
                    data4Pin,
                    data5Pin,
                    data6Pin,
                    data7Pin,
                    0, 0, 0, 0);
            if (handle == -1) {
                log.warn("LCD1602 не инициализирован: проверьте подключение дисплея");
            } else {
                Lcd.lcdClear(handle);
                log.info("LCD1602 инициализирован");
            }
        } catch (LinkageError | RuntimeException exception) {
            log.warn("LCD1602 недоступен, вывод на дисплей отключен: {}", exception.getMessage());
        }
        this.lcdHandle = handle;
    }

    @Override
    public synchronized void display(String text) {
        if (lcdHandle == -1) {
            return;
        }

        String normalized = text == null ? "" : text;
        String firstLine = normalized.substring(0, Math.min(LINE_LENGTH, normalized.length()));
        String secondLine = normalized.length() > LINE_LENGTH
                ? normalized.substring(LINE_LENGTH, Math.min(LINE_LENGTH * 2, normalized.length()))
                : "";

        try {
            Lcd.lcdClear(lcdHandle);
            Lcd.lcdPosition(lcdHandle, 0, 0);
            Lcd.lcdPuts(lcdHandle, firstLine);
            if (!secondLine.isEmpty()) {
                Lcd.lcdPosition(lcdHandle, 0, 1);
                Lcd.lcdPuts(lcdHandle, secondLine);
            }
        } catch (LinkageError | RuntimeException exception) {
            log.warn("Не удалось вывести результат на LCD1602: {}", exception.getMessage());
        }
    }
}
