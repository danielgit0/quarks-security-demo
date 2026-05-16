package com.secure.backend.profile.repository.entities;

import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** The enum Profile type. */
public enum ProfileType {
  /** Employer profile type. */
  EMPLOYER("employer"),
  /** Employee profile type. */
  EMPLOYEE("employee");

  private final String value;

  private static final Map<String, ProfileType> BY_VALUE =
      Stream.of(values()).collect(Collectors.toMap(v -> v.value.toLowerCase(), v -> v));

  ProfileType(String value) {
    this.value = value;
  }

  /**
   * Gets value.
   *
   * @return the value
   */
  public String getValue() {
    return value;
  }
}
