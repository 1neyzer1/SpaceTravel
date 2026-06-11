package com.spacetravel.exception;

/** Вхідна сутність невалідна: null або ще не збережена (transient, без id). */
public class InvalidEntityException extends RuntimeException {

    public InvalidEntityException(String message) {
        super(message);
    }
}
