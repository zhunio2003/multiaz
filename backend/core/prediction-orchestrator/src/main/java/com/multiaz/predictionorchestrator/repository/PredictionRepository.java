package com.multiaz.predictionorchestrator.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.multiaz.predictionorchestrator.model.Prediction;

public interface PredictionRepository extends JpaRepository<Prediction, UUID> {

    List<Prediction> findByUserIdOrderByCreatedAtDesc(String userId);
    Optional<Prediction> findByIdAndUserId(UUID id, String userId);
    
} 
