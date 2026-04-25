package com.familyleague.common.exception;

public class PredictionLockedException extends RuntimeException {
    public PredictionLockedException(String message) {
        super(message);
    }
}
