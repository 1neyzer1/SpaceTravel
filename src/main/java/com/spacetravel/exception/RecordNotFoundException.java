package com.spacetravel.exception;

/** У базі даних немає запису з таким id. */
public class RecordNotFoundException extends RuntimeException {

    public RecordNotFoundException(String message) {
        super(message);
    }
}
