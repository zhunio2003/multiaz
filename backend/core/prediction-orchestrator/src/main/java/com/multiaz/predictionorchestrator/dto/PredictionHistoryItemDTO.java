package com.multiaz.predictionorchestrator.dto;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import com.multiaz.predictionorchestrator.enums.PredictionStatus;
import com.multiaz.predictionorchestrator.model.Prediction;

public record PredictionHistoryItemDTO(
    UUID predictionId,
    String modelName,
    PredictionStatus status,
    Map<String, Object> inputData,
    Map<String, Object> outputData,
    LocalDateTime createdAt
) {
    public static PredictionHistoryItemDTO from(Prediction prediction) {
        return new PredictionHistoryItemDTO(
            prediction.getId(), prediction.getModelName(), prediction.getStatus(),
            prediction.getInputData(), prediction.getOutputData(), prediction.getCreatedAt()
        );
    } 
}