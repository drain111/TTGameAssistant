package com.ttgameassistant.identity.api;

import java.time.Instant;

public record HelloResponse(String greeting, Instant timestamp) {
}
