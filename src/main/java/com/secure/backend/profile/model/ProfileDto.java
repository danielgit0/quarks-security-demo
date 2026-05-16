package com.secure.backend.profile.model;

import java.util.UUID;

/** The type Profile dto. */
public record ProfileDto(
    UUID id, String firstName, String lastName, String number, ProfileTypeDto type, String email) {}
