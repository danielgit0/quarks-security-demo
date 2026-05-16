package com.secure.backend.company.model;

import java.util.UUID;

/** The type Company dto. */
public record CompanyDto(
    UUID id, String name, String address, CompanyContactPersonDto contactPerson) {}
