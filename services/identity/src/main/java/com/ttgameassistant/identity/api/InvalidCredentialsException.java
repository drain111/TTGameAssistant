package com.ttgameassistant.identity.api;

/**
 * Domain exception thrown when login fails. The api layer maps this to HTTP 401
 * Unauthorized with a uniform error response (does not reveal whether email exists).
 */
public class InvalidCredentialsException extends RuntimeException {

    public InvalidCredentialsException() {
        super("Invalid email or password");
    }
}