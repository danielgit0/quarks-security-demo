package com.secure.backend.company.model;

import java.util.UUID;

/** The type Company update dto. */
public record CompanyUpdateDto(UUID profileId, UUID id, String name, String address) {}
