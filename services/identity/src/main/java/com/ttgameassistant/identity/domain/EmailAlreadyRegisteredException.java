package com.ttgameassistant.identity.domain;

/**
 * Domain exception thrown when registration fails because the email is already taken.
 * The api layer maps this to HTTP 409 Conflict.
 */
public class EmailAlreadyRegisteredException extends RuntimeException {

    public EmailAlreadyRegisteredException(String email) {
        super("Email already registered: " + email);
    }
}