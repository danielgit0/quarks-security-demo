package com.secure.backend.company.service;

import com.secure.backend.company.model.CompanyCreateDto;
import com.secure.backend.company.model.CompanyDto;
import com.secure.backend.company.model.CompanyUpdateDto;
import com.secure.backend.company.model.mappers.CompanyMapper;
import com.secure.backend.company.repository.CompaniesRepository;
import com.secure.backend.company.repository.entities.Company;
import com.secure.backend.company.repository.filters.CompanyFilter;
import com.secure.backend.profile.repository.entities.Profile;
import com.secure.backend.user.model.UserDto;
import com.secure.backend.user.service.UsersService;
import com.secure.backend.utils.pagination.mappers.PaginationMapper;
import com.secure.backend.utils.pagination.model.PageResultDto;
import io.quarkus.hibernate.orm.panache.PanacheQuery;
import io.quarkus.panache.common.Parameters;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.ws.rs.NotFoundException;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** The type Companies service. */
@ApplicationScoped
public class CompaniesServiceImpl implements CompaniesService {

  private final EntityManager entityManager;
  private final CompaniesRepository companiesRepository;
  private final UsersService usersService;
  private final CompanyMapper companyMapper;
  private final PaginationMapper paginationMapper;

  /**
   * Instantiates a new Companies service.
   *
   * @param entityManager the entity manager
   * @param companiesRepository the companies repository
   * @param usersService the users service
   * @param companyMapper the company mapper
   * @param paginationMapper the pagination mapper
   */
  public CompaniesServiceImpl(
      EntityManager entityManager,
      CompaniesRepository companiesRepository,
      UsersService usersService,
      CompanyMapper companyMapper,
      PaginationMapper paginationMapper) {
    this.entityManager = entityManager;
    this.companiesRepository = companiesRepository;
    this.usersService = usersService;
    this.companyMapper = companyMapper;
    this.paginationMapper = paginationMapper;
  }

  @Override
  public PageResultDto<CompanyDto> getCompanies(CompanyFilter filter) {
    final Integer page = filter.paginationSettings.page();
    final PanacheQuery<Company> query =
        companiesRepository.findAll().page(page, filter.paginationSettings.pageSize());
    final List<Company> companies = query.list();
    final List<UUID> profilesIds =
        companies.stream().map(company -> company.getProfile().getId()).toList();
    final Map<UUID, UserDto> users = usersService.getUsersMap(profilesIds);

    return new PageResultDto<>(
        companyMapper.toDto(companies, users),
        paginationMapper.toDto(query.count(), query.pageCount(), page));
  }

  @Override
  public CompanyDto getCompany(UUID id, UUID profileId) throws NotFoundException {
    final PanacheQuery<Company> companyQuery =
        companiesRepository.find(
            "id = :id and profile.id = :profileId",
            Parameters.with("id", id).and("profileId", profileId));
    final Company company = companyQuery.firstResult();
    if (company == null) {
      throw new NotFoundException("Company [%s] not found".formatted(id));
    }
    final UserDto user = usersService.getUser(company.getProfile().getId());

    return companyMapper.toDto(company, user);
  }

  @Override
  public CompanyDto createCompany(CompanyCreateDto company) {
    final Profile profile = entityManager.getReference(Profile.class, company.profileId());
    Company newCompany = companyMapper.toEntity(profile, company);
    companiesRepository.persist(newCompany);

    final UserDto user = usersService.getUser(newCompany.getProfile().getId());
    return companyMapper.toDto(newCompany, user);
  }

  @Override
  public CompanyDto updateCompany(CompanyUpdateDto company) {
    PanacheQuery<Company> companyUpdateQuery =
        companiesRepository.find(
            "id = :id and profile.id = :profileId",
            Parameters.with("id", company.id()).and("profileId", company.profileId()));
    Company companyUpdate = companyUpdateQuery.firstResult();
    if (companyUpdate == null) {
      throw new NotFoundException("Company [%s] not found".formatted(company.id()));
    }

    final Profile profile = entityManager.getReference(Profile.class, company.profileId());

    companyUpdate.setName(company.name());
    companyUpdate.setProfile(profile);
    companyUpdate.setAddress(company.address());

    final UserDto user = usersService.getUser(companyUpdate.getProfile().getId());
    return companyMapper.toDto(companyUpdate, user);
  }

  @Override
  public void deleteCompany(UUID id, UUID profileId) {
    final PanacheQuery<Company> companyPanacheQuery =
        companiesRepository.find(
            "id = :id and profile.id = :profileId",
            Parameters.with("id", id).and("profileId", profileId));
    ;
    final Company company = companyPanacheQuery.firstResult();
    if (company == null) {
      throw new NotFoundException("Company [%s] not found".formatted(id));
    }

    if (companiesRepository.isPersistent(company)) {
      companiesRepository.delete(company);
    } else {
      throw new RuntimeException("The company [%s] is not persistent".formatted(id));
    }
  }

  @Override
  public void deleteProfileCompany(UUID profileId) {
    companiesRepository
        .find("profile.id = :profileId", Parameters.with("profileId", profileId))
        .stream()
        .toList()
        .forEach(company -> deleteCompany(company.getId(), profileId));
  }
}
