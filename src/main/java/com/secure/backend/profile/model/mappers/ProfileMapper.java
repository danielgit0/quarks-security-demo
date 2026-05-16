package com.secure.backend.profile.model.mappers;

import com.demo.backend.model.ProfileCreateRequest;
import com.demo.backend.model.ProfileResponse;
import com.demo.backend.model.ProfileUpdateRequest;
import com.secure.backend.profile.model.ProfileCreateDto;
import com.secure.backend.profile.model.ProfileDto;
import com.secure.backend.profile.model.ProfileTypeDto;
import com.secure.backend.profile.model.ProfileUpdateDto;
import com.secure.backend.profile.repository.entities.Profile;
import com.secure.backend.user.model.UserDto;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.mapstruct.Mapper;

/** The type Profile mapper. */
@Mapper(componentModel = "cdi")
public abstract class ProfileMapper {

  /**
   * To dto profile dto.
   *
   * @param entity the entity
   * @param user the user
   * @return the profile dto
   */
  public ProfileDto toDto(Profile entity, UserDto user) {

    return new ProfileDto(
        entity.getId(),
        entity.getFirstName(),
        entity.getLastName(),
        entity.getNumber(),
        ProfileTypeDto.fromValue(user.type()),
        user.email());
  }

  /**
   * To dto list.
   *
   * @param entities the entities
   * @param usersMapDto the users map dto
   * @return the list
   */
  public List<ProfileDto> toDto(List<Profile> entities, Map<UUID, UserDto> usersMapDto) {
    return entities.stream()
        .map(profile -> toDto(profile, usersMapDto.get(profile.getId())))
        .toList();
  }

  /**
   * To response profile response.
   *
   * @param dto the dto
   * @return the profile response
   */
  public abstract ProfileResponse toResponse(ProfileDto dto);

  /**
   * To response list.
   *
   * @param dtos the dtos
   * @return the list
   */
  public abstract List<ProfileResponse> toResponse(List<ProfileDto> dtos);

  /**
   * To dto profile create dto.
   *
   * @param id the id
   * @param type the type
   * @param request the request
   * @return the profile create dto
   */
  public abstract ProfileCreateDto toDto(
      UUID id, ProfileTypeDto type, ProfileCreateRequest request);

  /**
   * To entity profile.
   *
   * @param dto the dto
   * @return the profile
   */
  public abstract Profile toEntity(ProfileCreateDto dto);

  /**
   * To dto profile update dto.
   *
   * @param profile the profile
   * @return the profile update dto
   */
  public abstract ProfileUpdateDto toDto(ProfileUpdateRequest profile);

  /**
   * To entity profile.
   *
   * @param profile the profile
   * @return the profile
   */
  public abstract Profile toEntity(ProfileUpdateDto profile);
}
