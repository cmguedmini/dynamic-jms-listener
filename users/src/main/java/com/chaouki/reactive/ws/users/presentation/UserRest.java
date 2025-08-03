package com.chaouki.reactive.ws.users.presentation;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserRest {
    private UUID id;
    private String firstName;
    private String lastName;
    private String email;
}
