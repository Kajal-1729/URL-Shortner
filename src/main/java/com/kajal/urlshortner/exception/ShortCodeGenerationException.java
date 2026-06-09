package com.kajal.urlshortner.exception;

public class ShortCodeGenerationException extends RuntimeException {

    public ShortCodeGenerationException() {
        super("Could not generate a unique short code. Please try again.");
    }
}
