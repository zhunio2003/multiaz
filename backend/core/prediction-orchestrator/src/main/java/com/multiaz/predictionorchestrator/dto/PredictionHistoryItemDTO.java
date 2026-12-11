package com.multiaz.predictionorchestrator.dto;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import com.multiaz.predictionorchestrator.enums.PredictionStatus;

public record PredictionHistoryItemDTO(
    UUID predictionId,
    String modelName,
    PredictionStatus status,
    Map<String, Object> outputData,
    LocalDateTime createdAt
) {}