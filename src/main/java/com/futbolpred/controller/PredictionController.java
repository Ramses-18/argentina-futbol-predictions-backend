package com.futbolpred.controller;

import com.futbolpred.dto.PredictionRequest;
import com.futbolpred.dto.PredictionResponse;
import com.futbolpred.service.PredictionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/predictions")
@RequiredArgsConstructor
public class PredictionController {

    private final PredictionService predictionService;

    @PostMapping
    public ResponseEntity<PredictionResponse> submitPrediction(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody PredictionRequest request) {
        PredictionResponse response = predictionService.submitPrediction(userDetails.getUsername(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/my")
    public ResponseEntity<List<PredictionResponse>> getMyPredictions(
            @AuthenticationPrincipal UserDetails userDetails) {
        List<PredictionResponse> predictions = predictionService.getMyPredictions(userDetails.getUsername());
        return ResponseEntity.ok(predictions);
    }
}