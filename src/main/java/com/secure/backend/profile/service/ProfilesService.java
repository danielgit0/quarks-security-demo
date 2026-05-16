package com.secure.backend.profile.service;

import com.secure.backend.profile.model.ProfileCreateDto;
import com.secure.backend.profile.model.ProfileDto;
import com.secure.backend.profile.model.ProfileUpdateDto;
import com.secure.backend.profile.repository.filters.ProfileFilter;
import com.secure.backend.utils.pagination.model.PageResultDto;
import java.util.UUID;

/** The interface Profiles service. */
public interface ProfilesService {

  /**
   * Gets profiles.
   *
   * @param filter the filter
   * @return the profiles
   */
  PageResultDto<ProfileDto> getProfiles(ProfileFilter filter);

  /**
   * Gets profile.
   *
   * @param id the id
   * @return the profile
   */
  ProfileDto getProfile(UUID id);

  /**
   * Create profile profile dto.
   *
   * @param profile the profile
   * @return the profile dto
   */
  ProfileDto createProfile(ProfileCreateDto profile);

  /**
   * Update profile profile dto.
   *
   * @param profile the profile
   * @return the profile dto
   */
  ProfileDto updateProfile(ProfileUpdateDto profile);

  /**
   * Delete profile.
   *
   * @param id the id
   */
  void deleteProfile(UUID id);
}
