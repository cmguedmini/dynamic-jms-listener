package com.chaouki.reactive.ws.users.presentation;

import com.chaouki.reactive.ws.users.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }


    @PostMapping
    public Mono<ResponseEntity<UserRest>> createUser(@RequestBody @Valid Mono<CreateUserRequest> createUserRequest) {
        return userService.createUser(createUserRequest)
                .map(userRest -> ResponseEntity
                        .status(HttpStatus.CREATED)
                        .location(URI.create("/users/" + userRest.getId()))
                        .body(userRest)).defaultIfEmpty(ResponseEntity.notFound().build());
    }

    @GetMapping("/{userId}")
    public Mono<ResponseEntity<UserRest>> getUser(@PathVariable("userId") UUID id) {
        return userService.getUserById(id)
                .map(item -> ResponseEntity.ok().body(item))
                .switchIfEmpty(Mono.just(ResponseEntity.notFound().build()));
        }

    @GetMapping
    public Flux<UserRest> getUsers(@RequestParam(value = "offset", defaultValue = "0") int offset,
                                   @RequestParam(value = "limit", defaultValue = "50") int limit) {
        return Flux.just(
                new UserRest(UUID.randomUUID(), "Chaouki", "Mguedmini", "chawki.mguedmini@gmail.com"),
                new UserRest(UUID.randomUUID(), "Rym", "Mguedmini", "rym1974@gmail.com"),
                new UserRest(UUID.randomUUID(), "Malek", "Mguedmini", "malouka@gmail.com")
        );
    }
}
