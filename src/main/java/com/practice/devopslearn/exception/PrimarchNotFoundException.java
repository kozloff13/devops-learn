package com.practice.devopslearn.exception;

import java.util.UUID;

public class PrimarchNotFoundException extends RuntimeException {

    public PrimarchNotFoundException(UUID id) {
        super("Примарх с id " + id + " не найден");
    }
}
