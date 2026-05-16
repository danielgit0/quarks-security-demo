package com.secure.backend.profile.model;

import java.util.UUID;

/** The type Profile update dto. */
public record ProfileUpdateDto(
    UUID id, String firstName, String lastName, String number, ProfileTypeDto type) {}
