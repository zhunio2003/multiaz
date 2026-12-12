package com.multiaz.predictionorchestrator.dto;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import com.multiaz.predictionorchestrator.enums.PredictionStatus;
import com.multiaz.predictionorchestrator.model.Prediction;

public record PredictionDetailDTO(
    UUID predictionId,
    String modelId,
    String modelName,
    Map<String, Object> inputData,
    Map<String, Object> outputData,
    PredictionStatus status,
    LocalDateTime createdAt,
    LocalDateTime completedAt
) {
    public static PredictionDetailDTO from(Prediction prediction) {

        return new PredictionDetailDTO(
            prediction.getId(), prediction.getModelId(), prediction.getModelName(), prediction.getInputData(), 
            prediction.getOutputData(), prediction.getStatus(), prediction.getCreatedAt(), prediction.getCompletedAt()
        );

    }
}