package com.futbolpred.exception;

public class PredictionNotAllowedException extends RuntimeException {
    public PredictionNotAllowedException(String message) {
        super(message);
    }
}