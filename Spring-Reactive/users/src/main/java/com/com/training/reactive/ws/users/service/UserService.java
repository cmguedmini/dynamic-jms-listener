package com.com.training.reactive.ws.users.service;

import java.util.UUID;

import com.com.training.reactive.ws.users.presentation.CreateUserRequest;
import com.com.training.reactive.ws.users.presentation.UserRest;

import reactor.core.publisher.Mono;

public interface UserService {
	
	Mono<UserRest> createUser(Mono<CreateUserRequest> mono);
	
	Mono<UserRest> getById(UUID id);

}
