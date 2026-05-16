package com.secure.backend.profile.model;

import java.util.UUID;

/** The type Profile create dto. */
public record ProfileCreateDto(
    UUID id, String firstName, String lastName, String number, ProfileTypeDto type) {}
