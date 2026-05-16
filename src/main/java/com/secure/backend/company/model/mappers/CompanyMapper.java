package com.secure.backend.company.model.mappers;

import com.demo.backend.model.CompanyCreateRequest;
import com.demo.backend.model.CompanyResponse;
import com.demo.backend.model.CompanyUpdateRequest;
import com.secure.backend.company.model.CompanyContactPersonDto;
import com.secure.backend.company.model.CompanyCreateDto;
import com.secure.backend.company.model.CompanyDto;
import com.secure.backend.company.model.CompanyUpdateDto;
import com.secure.backend.company.repository.entities.Company;
import com.secure.backend.profile.repository.entities.Profile;
import com.secure.backend.user.model.UserDto;
import com.secure.backend.user.model.mappers.UserMapper;
import jakarta.inject.Inject;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.mapstruct.Mapper;

/** The type Company mapper. */
@Mapper(
    componentModel = "cdi",
    uses = {UserMapper.class})
public abstract class CompanyMapper {

  /** The User mapper. */
  @Inject UserMapper userMapper;

  /**
   * To dto company dto.
   *
   * @param entity the entity
   * @param user the user
   * @return the company dto
   */
  public CompanyDto toDto(Company entity, UserDto user) {
    return new CompanyDto(
        entity.getId(),
        entity.getName(),
        entity.getAddress(),
        new CompanyContactPersonDto(
            entity.getProfile().getId(),
            entity.getProfile().getFirstName() + " " + entity.getProfile().getLastName(),
            entity.getProfile().getNumber(),
            user.email()));
  }

  /**
   * To dto list.
   *
   * @param entities the entities
   * @param usersMapDto the users map dto
   * @return the list
   */
  public List<CompanyDto> toDto(List<Company> entities, Map<UUID, UserDto> usersMapDto) {
    return entities.stream()
        .map(company -> toDto(company, usersMapDto.get(company.getProfile().getId())))
        .toList();
  }

  /**
   * To response company response.
   *
   * @param dto the dto
   * @return the company response
   */
  public abstract CompanyResponse toResponse(CompanyDto dto);

  /**
   * To response list.
   *
   * @param dtos the dtos
   * @return the list
   */
  public abstract List<CompanyResponse> toResponse(List<CompanyDto> dtos);

  /**
   * To dto company create dto.
   *
   * @param profileId the profile id
   * @param request the request
   * @return the company create dto
   */
  public CompanyCreateDto toDto(UUID profileId, CompanyCreateRequest request) {
    return new CompanyCreateDto(profileId, request.getName(), request.getAddress());
  }

  /**
   * To dto company update dto.
   *
   * @param profileId the profile id
   * @param request the request
   * @return the company update dto
   */
  public CompanyUpdateDto toDto(UUID profileId, CompanyUpdateRequest request) {
    return new CompanyUpdateDto(
        profileId, request.getId(), request.getName(), request.getAddress());
  }

  /**
   * To entity company.
   *
   * @param profile the profile
   * @param dto the dto
   * @return the company
   */
  public Company toEntity(Profile profile, CompanyCreateDto dto) {
    Company entity = new Company();
    entity.setName(dto.name());
    entity.setAddress(dto.address());
    entity.setProfile(profile);
    return entity;
  }

  /**
   * To entity company.
   *
   * @param profile the profile
   * @param dto the dto
   * @return the company
   */
  public Company toEntity(Profile profile, CompanyUpdateDto dto) {
    Company entity = new Company();
    entity.setId(dto.id());
    entity.setName(dto.name());
    entity.setAddress(dto.address());
    entity.setProfile(profile);
    return entity;
  }
}
