package com.secure.backend.user.model;

import java.util.UUID;

/** The type User dto. */
public record UserDto(UUID id, String email, String type) {}
