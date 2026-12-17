package com.multiaz.predictionorchestrator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.reactive.function.client.WebClient;
import com.multiaz.predictionorchestrator.client.ModelRegistryClient;
import com.multiaz.predictionorchestrator.dto.PredictionDetailDTO;
import com.multiaz.predictionorchestrator.dto.PredictionHistoryItemDTO;
import com.multiaz.predictionorchestrator.enums.PredictionStatus;
import com.multiaz.predictionorchestrator.exception.PredictionNotFoundException;
import com.multiaz.predictionorchestrator.model.Prediction;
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

    @Test
    void shouldMapPredictionsToHistoryItemsWhenUserHasPredictions() {

        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();

        Prediction prediction1 = Prediction.builder()
                                    .id(id1)
                                    .modelId("model-1")
                                    .modelName("fake-news-detector")
                                    .userId("user-1")
                                    .status(PredictionStatus.COMPLETED)
                                    .inputData(Map.of("text", "notice 1"))
                                    .outputData(Map.of("result", "FAKE", "confidence", 0.90))
                                    .createdAt(LocalDateTime.of(2026, 12, 11, 10, 0))
                                    .completedAt(LocalDateTime.of(2026, 12, 12, 10, 0))
                                    .build();

        Prediction prediction2 = Prediction.builder()
                                    .id(id2)
                                    .modelId("model-2")
                                    .modelName("job-recommender")
                                    .userId("user-1")
                                    .status(PredictionStatus.FAILED)
                                    .inputData(Map.of("text", "notice 2"))
                                    .outputData(Map.of("result", "Software", "confidence", 0.87))
                                    .createdAt(LocalDateTime.of(2026, 12, 6, 10, 0))
                                    .completedAt(LocalDateTime.of(2026, 12, 14, 10, 0))
                                    .build();

        PredictionHistoryItemDTO expected1 = new PredictionHistoryItemDTO(id1,  "fake-news-detector", PredictionStatus.COMPLETED, Map.of("text", "notice 1"), Map.of("result", "FAKE", "confidence", 0.90), LocalDateTime.of(2026, 12, 11, 10, 0));
        PredictionHistoryItemDTO expected2 = new PredictionHistoryItemDTO(id2,  "job-recommender", PredictionStatus.FAILED, Map.of("text", "notice 2"), Map.of("result", "Software", "confidence", 0.87), LocalDateTime.of(2026, 12, 6, 10, 0));

        when(predictionRepository.findByUserIdOrderByCreatedAtDesc("user-1")).thenReturn(List.of(prediction1, prediction2));

        List<PredictionHistoryItemDTO> response = predictionService.getHistory("user-1");

        assertEquals(List.of(expected1, expected2), response);

    }

    @Test
    void shouldReturnDetailWhenPredictionBelongsToUser() {

        UUID id1 = UUID.randomUUID();
        String userId = "user-id";

        Prediction prediction = Prediction.builder()
                                    .id(id1)
                                    .modelId("model-1")
                                    .modelName("fake-news-detector")
                                    .userId(userId)
                                    .status(PredictionStatus.COMPLETED)
                                    .inputData(Map.of("text", "notice 1"))
                                    .outputData(Map.of("result", "FAKE", "confidence", 0.90))
                                    .createdAt(LocalDateTime.of(2026, 12, 11, 10, 0))
                                    .completedAt(LocalDateTime.of(2026, 12, 12, 10, 0))
                                    .build();

        PredictionDetailDTO expected = new PredictionDetailDTO(
                                    id1,
                                    "model-1",
                                    "fake-news-detector",
                                    Map.of("text", "notice 1"),
                                    Map.of("result", "FAKE", "confidence", 0.90),
                                    PredictionStatus.COMPLETED,
                                    LocalDateTime.of(2026, 12, 11, 10, 0),
                                    LocalDateTime.of(2026, 12, 12, 10, 0)
        );

        when(predictionRepository.findByIdAndUserId(id1, userId)).thenReturn(Optional.of(prediction));


        PredictionDetailDTO response = predictionService.getPredictionDetail(id1, userId);


        assertEquals(expected, response);
        verify(predictionRepository).findByIdAndUserId(id1, userId);

    }

    @Test
    void shouldThrowNotFoundWhenPredictionDoesNotBelongsToUser() {

        UUID id = UUID.randomUUID();
        String userId = "user-id";

        when(predictionRepository.findByIdAndUserId(id, userId)).thenReturn(Optional.empty());

        assertThrows(PredictionNotFoundException.class, () ->
            predictionService.getPredictionDetail(id, userId)
        );

    }

    
}
