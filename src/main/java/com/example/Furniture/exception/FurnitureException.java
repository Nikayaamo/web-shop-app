package com.example.Furniture.exception;

public class FurnitureException extends RuntimeException {
    public FurnitureException(String message) {
        super(message);
    }

    public FurnitureException(String message, Throwable cause) {
        super(message, cause);
    }
}
