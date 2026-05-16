package com.secure.backend.company.model;

import java.util.UUID;

/** The type Company contact person dto. */
public record CompanyContactPersonDto(UUID id, String name, String number, String email) {}
