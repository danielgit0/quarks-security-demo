package com.secure.backend.profile.model;

/** The enum Profile type dto. */
public enum ProfileTypeDto {
  /** Employer profile type dto. */
  EMPLOYER("employer"),
  /** Employee profile type dto. */
  EMPLOYEE("employee");

  private final String value;

  ProfileTypeDto(String value) {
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

  /**
   * From value profile type dto.
   *
   * @param value the value
   * @return the profile type dto
   */
  public static ProfileTypeDto fromValue(String value) {
    return switch (value) {
      case "employer", "EMPLOYER" -> EMPLOYER;
      case "employee", "EMPLOYEE" -> EMPLOYEE;
      default -> throw new IllegalArgumentException("Unknown ProfileType value: " + value);
    };
  }
}
