package com.example.calculator.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CalculatorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void calculatesArabicExpressionThroughJsonApi() throws Exception {
        mockMvc.perform(post("/api/calculate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"num1\":\"42\",\"operation\":\"+\",\"num2\":\"8\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.expression").value("42 + 8"))
                .andExpect(jsonPath("$.result").value("50"))
                .andExpect(jsonPath("$.numeralSystem").value("arabic"));
    }

    @Test
    void calculatesRomanExpressionThroughJsonApi() throws Exception {
        mockMvc.perform(post("/api/calculate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"num1\":\"XIV\",\"operation\":\"+\",\"num2\":\"V\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.expression").value("XIV + V"))
                .andExpect(jsonPath("$.result").value("XIX"))
                .andExpect(jsonPath("$.numeralSystem").value("roman"));
    }

    @Test
    void returnsReadableErrorForInvalidExpression() throws Exception {
        mockMvc.perform(post("/api/calculate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"num1\":\"X\",\"operation\":\"+\",\"num2\":\"2\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("арабские и римские")));
    }

    @Test
    void keepsLegacyGetEndpointCompatible() throws Exception {
        mockMvc.perform(get("/calculate")
                        .param("num1", "10")
                        .param("op", "-")
                        .param("num2", "4"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Результат: 6")));
    }

    @Test
    void returnsPlainTextSuccessResponseForLegacyCalculationError() throws Exception {
        mockMvc.perform(get("/calculate")
                        .param("num1", "X")
                        .param("op", "+")
                        .param("num2", "2"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Ошибка: Нельзя использовать арабские и римские числа")));
    }

    @Test
    void returnsPlainTextErrorWhenLegacyParametersAreMissing() throws Exception {
        mockMvc.perform(get("/calculate")
                        .param("num1", "10")
                        .param("op", "-"))
                .andExpect(status().isOk())
                .andExpect(content().string("Ошибка: Неверные параметры запроса"));
    }

    @Test
    void returnsPlainTextErrorWhenLegacyParametersAreBlank() throws Exception {
        mockMvc.perform(get("/calculate")
                        .param("num1", "")
                        .param("op", "-")
                        .param("num2", "4"))
                .andExpect(status().isOk())
                .andExpect(content().string("Ошибка: Неверные параметры запроса"));
    }

    @Test
    void servesWebInterface() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(forwardedUrl("index.html"));

        mockMvc.perform(get("/index.html"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Калькулятор арабских и римских чисел")));
    }

    @Test
    void servesTeacherDemoControlsInWebInterface() throws Exception {
        mockMvc.perform(get("/index.html"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Контрольные ошибки")))
                .andExpect(content().string(containsString("data-example=\"X|+|2\"")))
                .andExpect(content().string(containsString("data-example=\"IIII|+|I\"")))
                .andExpect(content().string(containsString("data-example=\"10|/|0\"")));
    }
}
