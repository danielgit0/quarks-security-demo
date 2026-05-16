package com.secure.backend.profile;

import static com.secure.backend.utils.security.Scopes.SCOPE_PROFILE_READ;
import static com.secure.backend.utils.security.Scopes.SCOPE_PROFILE_WRITE;
import static jakarta.ws.rs.core.Response.Status.CREATED;
import static jakarta.ws.rs.core.Response.Status.NO_CONTENT;
import static jakarta.ws.rs.core.Response.Status.OK;

import com.demo.backend.api.ProfileApi;
import com.demo.backend.model.ProfileCreateRequest;
import com.demo.backend.model.ProfileUpdateRequest;
import com.demo.backend.model.ProfilesResponse;
import com.secure.backend.profile.model.ProfileDto;
import com.secure.backend.profile.model.ProfileTypeDto;
import com.secure.backend.profile.model.ProfileUpdateDto;
import com.secure.backend.profile.model.mappers.ProfileMapper;
import com.secure.backend.profile.repository.filters.ProfileFilter;
import com.secure.backend.profile.service.ProfilesService;
import com.secure.backend.utils.pagination.mappers.PaginationMapper;
import com.secure.backend.utils.pagination.model.PageResultDto;
import com.secure.backend.utils.pagination.model.PaginationSettings;
import io.netty.util.internal.StringUtil;
import io.quarkus.security.PermissionsAllowed;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.core.Response;
import java.util.UUID;
import org.eclipse.microprofile.jwt.JsonWebToken;

/** The type Profile resource. */
public class ProfileResourceImpl implements ProfileApi {

  private final ProfilesService profilesService;
  private final ProfileMapper profileMapper;
  private final PaginationMapper paginationMapper;

  /** The Jwt. */
  @Inject JsonWebToken jwt;

  /**
   * Instantiates a new Profile resource.
   *
   * @param profilesService the profiles service
   * @param profileMapper the profile mapper
   * @param paginationMapper the pagination mapper
   */
  public ProfileResourceImpl(
      ProfilesService profilesService,
      ProfileMapper profileMapper,
      PaginationMapper paginationMapper) {
    this.profilesService = profilesService;
    this.profileMapper = profileMapper;
    this.paginationMapper = paginationMapper;
  }

  @PermissionsAllowed(SCOPE_PROFILE_READ)
  @Override
  public Response getProfiles(
      final String profileType, final Integer page, final Integer pageSize) {
    ProfileFilter filter = new ProfileFilter();

    if (!StringUtil.isNullOrEmpty(profileType)) {
      filter.profileType = profileType;
    }

    filter.paginationSettings = new PaginationSettings(page, pageSize);

    final PageResultDto<ProfileDto> result = profilesService.getProfiles(filter);

    ProfilesResponse response = new ProfilesResponse();
    response.data(profileMapper.toResponse(result.data));
    response.pagination(paginationMapper.toResponse(result.pagination));
    return Response.status(OK).entity(response).build();
  }

  @PermissionsAllowed(SCOPE_PROFILE_READ)
  @Override
  public Response getProfile(UUID id) {
    return Response.status(OK)
        .entity(profileMapper.toResponse(profilesService.getProfile(id)))
        .build();
  }

  @Transactional
  @PermissionsAllowed(SCOPE_PROFILE_WRITE)
  @Override
  public Response createProfile(ProfileCreateRequest profileCreateRequest) {
    final UUID profileId = UUID.fromString(jwt.getSubject());
    final String userType = jwt.getClaim("userType");
    final ProfileTypeDto type = ProfileTypeDto.fromValue(userType);
    return Response.status(CREATED)
        .entity(
            profileMapper.toResponse(
                profilesService.createProfile(
                    profileMapper.toDto(profileId, type, profileCreateRequest))))
        .build();
  }

  @Transactional
  @PermissionsAllowed(SCOPE_PROFILE_WRITE)
  @Override
  public Response updateProfile(UUID id, ProfileUpdateRequest profileUpdateRequest) {
    validateProfileId(id);

    final ProfileUpdateDto profile = profileMapper.toDto(profileUpdateRequest);
    return Response.status(OK)
        .entity(profileMapper.toResponse(profilesService.updateProfile(profile)))
        .build();
  }

  @Transactional
  @PermissionsAllowed(SCOPE_PROFILE_WRITE)
  @Override
  public Response deleteProfile(UUID id) {
    validateProfileId(id);

    profilesService.deleteProfile(id);
    return Response.status(NO_CONTENT).build();
  }

  private void validateProfileId(final UUID id) {
    final UUID profileId = UUID.fromString(jwt.getSubject());
    if (!id.equals(profileId)) {
      throw new ForbiddenException(
          "Trying to write a different profile than the authenticated one.");
    }
  }
}
