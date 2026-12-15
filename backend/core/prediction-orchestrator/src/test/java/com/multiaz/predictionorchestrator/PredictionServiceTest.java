package com.multiaz.predictionorchestrator;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.reactive.function.client.WebClient;
import com.multiaz.predictionorchestrator.client.ModelRegistryClient;
import com.multiaz.predictionorchestrator.dto.PredictionHistoryItemDTO;
import com.multiaz.predictionorchestrator.repository.PredictionRepository;
import com.multiaz.predictionorchestrator.service.PredictionService;

@ExtendWith(MockitoExtension.class)
class PredictionServiceTest {
    
    @Mock private ModelRegistryClient modelRegistryClient;
    @Mock private PredictionRepository predictionRepository;
    @Mock private WebClient.Builder webClientBuilder;

    @InjectMocks
    private PredictionService predictionService;

    @Test
    void shouldReturnEmptyListWhenUserHasNoPredictions() {
        
        String userId = "user-id";

        when(predictionRepository.findByUserIdOrderByCreatedAtDesc(userId)).thenReturn(List.of());
        
        List<PredictionHistoryItemDTO> response = predictionService.getHistory(userId);

        assertTrue(response.isEmpty());

    }
}
