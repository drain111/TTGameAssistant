package com.ttgameassistant.identity.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record HelloRequest(
        @NotBlank @Size(max = 64) String name
) {
}
