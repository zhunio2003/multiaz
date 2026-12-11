package com.multiaz.predictionorchestrator.dto;

import java.time.LocalDateTime;
import java.util.Map;

import com.multiaz.predictionorchestrator.enums.PredictionStatus;

public record PredictionResponseDTO(
    String modelId,
    LocalDateTime createdAt,
    PredictionStatus status,
    String modelName,
    String predictionId,
    Map<String, Object> result
) {}
