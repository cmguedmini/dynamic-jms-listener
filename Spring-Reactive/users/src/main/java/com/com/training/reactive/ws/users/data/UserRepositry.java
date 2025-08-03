package com.com.training.reactive.ws.users.data;

import java.util.UUID;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepositry extends ReactiveCrudRepository<UserEntity, UUID> {

}
