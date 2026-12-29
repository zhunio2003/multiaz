package com.multiaz.predictionorchestrator;

import com.multiaz.predictionorchestrator.controller.PredictionController;
import com.multiaz.predictionorchestrator.service.PredictionService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(PredictionController.class)
class PredictionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PredictionService predictionService;

    @Test
    void shouldReturn200WithHistoryWhenUserHasPrediction() {
        
    }
    
}