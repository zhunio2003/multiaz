package com.multiaz.predictionorchestrator.dto;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import com.multiaz.predictionorchestrator.enums.PredictionStatus;

public record PredictionDetailDTO(
    UUID predictionId,
    String modelId,
    String modelName,
    Map<String, Object> inputData,
    Map<String, Object> outputData,
    PredictionStatus status,
    LocalDateTime createdAt,
    LocalDateTime completedAt
) {}