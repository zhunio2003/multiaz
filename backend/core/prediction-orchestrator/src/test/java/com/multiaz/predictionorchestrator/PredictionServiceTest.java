package com.multiaz.predictionorchestrator;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.reactive.function.client.WebClient;

import com.multiaz.predictionorchestrator.client.ModelRegistryClient;
import com.multiaz.predictionorchestrator.repository.PredictionRepository;
import com.multiaz.predictionorchestrator.service.PredictionService;

@ExtendWith(MockitoExtension.class)
class PredictionServiceTest {
    
    @Mock private ModelRegistryClient modelRegistryClient;
    @Mock private PredictionRepository predictionRepository;
    @Mock private WebClient.Builder webClientBuilder;

    @InjectMocks
    private PredictionService predictionService;
}
