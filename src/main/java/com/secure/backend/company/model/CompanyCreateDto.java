package com.secure.backend.company.model;

import java.util.UUID;

/** The type Company create dto. */
public record CompanyCreateDto(UUID profileId, String name, String address) {}
