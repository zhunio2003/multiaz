package com.multiaz.predictionorchestrator.dto;

import java.util.Map;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PredictionRequestDTO(
    @NotBlank String modelId,
    @NotNull Map<String, Object> inputData
) {}
