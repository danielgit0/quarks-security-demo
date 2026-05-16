package com.secure.backend.profile.service;

import com.secure.backend.profile.model.ProfileCreateDto;
import com.secure.backend.profile.model.ProfileDto;
import com.secure.backend.profile.model.ProfileUpdateDto;
import com.secure.backend.profile.model.mappers.ProfileMapper;
import com.secure.backend.profile.repository.ProfilesRepository;
import com.secure.backend.profile.repository.entities.Profile;
import com.secure.backend.profile.repository.filters.ProfileFilter;
import com.secure.backend.user.model.UserDto;
import com.secure.backend.user.service.UsersService;
import com.secure.backend.utils.pagination.mappers.PaginationMapper;
import com.secure.backend.utils.pagination.model.PageResultDto;
import io.quarkus.hibernate.orm.panache.PanacheQuery;
import io.quarkus.panache.common.Page;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.NotFoundException;
import java.util.List;
import java.util.UUID;

/** The type Profiles service. */
@ApplicationScoped
public class ProfilesServiceImpl implements ProfilesService {

  private final ProfilesRepository profilesRepository;
  private final UsersService usersService;
  private final ProfileMapper profileMapper;
  private final PaginationMapper paginationMapper;

  /**
   * Instantiates a new Profiles service.
   *
   * @param profilesRepository the profiles repository
   * @param usersService the users service
   * @param profileMapper the profile mapper
   * @param paginationMapper the pagination mapper
   */
  public ProfilesServiceImpl(
      ProfilesRepository profilesRepository,
      UsersService usersService,
      ProfileMapper profileMapper,
      PaginationMapper paginationMapper) {
    this.profilesRepository = profilesRepository;
    this.usersService = usersService;
    this.profileMapper = profileMapper;
    this.paginationMapper = paginationMapper;
  }

  @Override
  public PageResultDto<ProfileDto> getProfiles(final ProfileFilter filter) {
    final Integer page = filter.paginationSettings.page();
    final PanacheQuery<Profile> query =
        profilesRepository
            .findFiltered(filter)
            .page(Page.of(page, filter.paginationSettings.pageSize()));

    final List<Profile> profiles = query.list().stream().toList();
    final List<UUID> profilesIds = profiles.stream().map(Profile::getId).toList();
    final List<ProfileDto> profileDtos =
        profileMapper.toDto(profiles, usersService.getUsersMap(profilesIds));

    return new PageResultDto<>(
        profileDtos, paginationMapper.toDto(query.count(), query.pageCount(), page));
  }

  @Override
  public ProfileDto getProfile(UUID id) {
    final UserDto userDto = usersService.getUser(id);
    final Profile profile = profilesRepository.findById(id);

    if (profile == null) {
      throw new NotFoundException("Profile [%s] not found".formatted(id));
    }

    return profileMapper.toDto(profile, userDto);
  }

  @Override
  public ProfileDto createProfile(ProfileCreateDto profile) {
    final UUID id = profile.id();
    final UserDto userDto = usersService.getUser(id);
    final Profile newProfile = profileMapper.toEntity(profile);

    profilesRepository.persist(newProfile);

    return profileMapper.toDto(profilesRepository.findById(id), userDto);
  }

  @Override
  public ProfileDto updateProfile(ProfileUpdateDto profile) {
    Profile profileUpdate = profilesRepository.findById(profile.id());

    if (profileUpdate == null) {
      throw new NotFoundException("Profile [%s] not found".formatted(profile.id()));
    }

    final Profile p = profileMapper.toEntity(profile);

    final UUID id = profile.id();
    profileUpdate.setId(p.getId());
    profileUpdate.setFirstName(p.getFirstName());
    profileUpdate.setLastName(p.getLastName());
    profileUpdate.setNumber(p.getNumber());
    profileUpdate.setType(p.getType());

    final UserDto user = usersService.getUser(profileUpdate.getId());

    return profileMapper.toDto(profilesRepository.findById(id), user);
  }

  @Override
  public void deleteProfile(UUID id) {
    final Profile profile = profilesRepository.findById(id);

    if (profile == null) {
      throw new NotFoundException("Profile [%s] not found".formatted(id));
    }

    if (profilesRepository.isPersistent(profile)) {
      profilesRepository.delete(profile);
    } else {
      throw new RuntimeException("The profile [%s] is not persistent".formatted(id));
    }
  }
}
