package com.com.training.reactive.ws.users.presentation;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.com.training.reactive.ws.users.service.UserService;

import jakarta.validation.Valid;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/users") // http://localhost:8080/users
public class UserController {

	private final UserService userService;

	public UserController(UserService userService) {
		super();
		this.userService = userService;
	}

	@PostMapping
	public Mono<ResponseEntity<UserRest>> createUser(@RequestBody @Valid Mono<CreateUserRequest> createUserRequest) {
		return userService.createUser(createUserRequest)
				.map(item -> ResponseEntity.status(HttpStatus.CREATED).body(item));

	}

	@GetMapping("/{userId}")
	public Mono<ResponseEntity<UserRest>> getUser(@PathVariable("userId") UUID userId) {
		return userService.getById(userId)
				.map(item -> ResponseEntity.status(HttpStatus.OK).body(item))
				.switchIfEmpty(Mono.just(ResponseEntity.status(HttpStatus.NOT_FOUND).build()));
	}

	@GetMapping
	public Flux<UserRest> getUsers(@RequestParam(value = "offset", defaultValue = "0") int offset,
			@RequestParam(value = "limit", defaultValue = "50") int limits) {
		return Flux.just(new UserRest(UUID.randomUUID(), "firstName", "lastName", "email"),
				new UserRest(UUID.randomUUID(), "firstName1", "lastName1", "email1"),
				new UserRest(UUID.randomUUID(), "firstName2", "lastName2", "email2"));
	}
}
