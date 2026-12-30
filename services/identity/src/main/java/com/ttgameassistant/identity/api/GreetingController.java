package com.ttgameassistant.identity.api;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.time.Clock;
import java.time.Instant;

@RestController
@RequestMapping("/api")
public class GreetingController {

    private final Clock clock;

    public GreetingController(Clock clock) {
        this.clock = clock;
    }

    @PostMapping("/hello")
    @ResponseStatus(HttpStatus.OK)
    public HelloResponse hello(@Valid @RequestBody HelloRequest request) {
        return new HelloResponse("Hello, " + request.name() + "!", Instant.now(clock));
    }
}
