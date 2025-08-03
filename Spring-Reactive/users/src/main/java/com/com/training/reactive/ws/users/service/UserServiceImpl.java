package com.com.training.reactive.ws.users.service;

import java.util.UUID;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import com.com.training.reactive.ws.users.data.UserEntity;
import com.com.training.reactive.ws.users.data.UserRepositry;
import com.com.training.reactive.ws.users.presentation.CreateUserRequest;
import com.com.training.reactive.ws.users.presentation.UserRest;

import reactor.core.publisher.Mono;

@Service
public class UserServiceImpl implements UserService {

	private final UserRepositry userRepositry;

	public UserServiceImpl(UserRepositry userRepositry) {
		this.userRepositry = userRepositry;
	}

	@Override
	public Mono<UserRest> createUser(Mono<CreateUserRequest> createUserRequest) {
		return createUserRequest
				.mapNotNull(user -> convertToEntity(user))
				.flatMap(userEntity -> userRepositry.save(userEntity))
				.mapNotNull(item -> convertToRest(item));
	}

	private UserEntity convertToEntity(CreateUserRequest item) {
		UserEntity userEntity = new UserEntity();
		BeanUtils.copyProperties(item, userEntity);

		return userEntity;
	}

	private UserRest convertToRest(UserEntity userEntity) {
		UserRest userRest = new UserRest();

		BeanUtils.copyProperties(userEntity, userRest);
		return userRest;
	}

	@Override
	public Mono<UserRest> getById(UUID id) {
		// TODO Auto-generated method stub
		return userRepositry.findById(id)
				.mapNotNull(item -> convertToRest(item));
	}

}
