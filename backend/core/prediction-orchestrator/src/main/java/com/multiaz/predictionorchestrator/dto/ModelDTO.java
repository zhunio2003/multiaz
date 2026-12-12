package com.multiaz.predictionorchestrator.dto;

public record ModelDTO(
    String id,
    String name,
    String endpointUrl,
    String status
) {}
