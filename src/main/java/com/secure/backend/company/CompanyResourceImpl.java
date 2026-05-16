package com.secure.backend.company;

import static com.secure.backend.utils.security.Scopes.SCOPE_COMPANY_READ;
import static com.secure.backend.utils.security.Scopes.SCOPE_COMPANY_WRITE;
import static jakarta.ws.rs.core.Response.Status.CREATED;
import static jakarta.ws.rs.core.Response.Status.NO_CONTENT;
import static jakarta.ws.rs.core.Response.Status.OK;

import com.demo.backend.api.CompanyApi;
import com.demo.backend.model.CompaniesResponse;
import com.demo.backend.model.CompanyCreateRequest;
import com.demo.backend.model.CompanyUpdateRequest;
import com.secure.backend.company.model.CompanyCreateDto;
import com.secure.backend.company.model.CompanyDto;
import com.secure.backend.company.model.CompanyUpdateDto;
import com.secure.backend.company.model.mappers.CompanyMapper;
import com.secure.backend.company.repository.filters.CompanyFilter;
import com.secure.backend.company.service.CompaniesService;
import com.secure.backend.utils.pagination.mappers.PaginationMapper;
import com.secure.backend.utils.pagination.model.PageResultDto;
import com.secure.backend.utils.pagination.model.PaginationSettings;
import io.quarkus.security.PermissionsAllowed;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.core.Response;
import java.util.UUID;
import org.eclipse.microprofile.jwt.JsonWebToken;

/** The type Company resource. */
public class CompanyResourceImpl implements CompanyApi {

  private final CompaniesService companiesService;
  private final CompanyMapper companyMapper;
  private final PaginationMapper paginationMapper;

  /** The Jwt. */
  @Inject JsonWebToken jwt;

  /**
   * Instantiates a new Company resource.
   *
   * @param companiesService the companies service
   * @param companyMapper the company mapper
   * @param paginationMapper the pagination mapper
   */
  public CompanyResourceImpl(
      CompaniesService companiesService,
      CompanyMapper companyMapper,
      PaginationMapper paginationMapper) {
    this.companiesService = companiesService;
    this.companyMapper = companyMapper;
    this.paginationMapper = paginationMapper;
  }

  @PermissionsAllowed(SCOPE_COMPANY_READ)
  @Override
  public Response getCompanies(Integer page, Integer pageSize) {
    CompanyFilter filter = new CompanyFilter();
    filter.paginationSettings = new PaginationSettings(page, pageSize);

    final PageResultDto<CompanyDto> result = companiesService.getCompanies(filter);

    CompaniesResponse response = new CompaniesResponse();
    response.setData(companyMapper.toResponse(result.data));
    response.pagination(paginationMapper.toResponse(result.pagination));
    return Response.status(OK).entity(response).build();
  }

  @PermissionsAllowed(SCOPE_COMPANY_READ)
  @Override
  public Response getCompany(UUID id) {
    final UUID profileId = UUID.fromString(jwt.getSubject());
    return Response.status(OK)
        .entity(companyMapper.toResponse(companiesService.getCompany(id, profileId)))
        .build();
  }

  @Transactional
  @PermissionsAllowed(SCOPE_COMPANY_WRITE)
  @Override
  public Response createCompany(CompanyCreateRequest companyCreateRequest) {
    final UUID profileId = UUID.fromString(jwt.getSubject());
    final CompanyCreateDto company = companyMapper.toDto(profileId, companyCreateRequest);

    return Response.status(CREATED)
        .entity(companyMapper.toResponse(companiesService.createCompany(company)))
        .build();
  }

  @Transactional
  @PermissionsAllowed(SCOPE_COMPANY_WRITE)
  @Override
  public Response updateCompany(UUID id, CompanyUpdateRequest companyUpdateRequest) {
    final UUID profileId = UUID.fromString(jwt.getSubject());
    final CompanyUpdateDto company = companyMapper.toDto(profileId, companyUpdateRequest);

    return Response.status(OK)
        .entity(companyMapper.toResponse(companiesService.updateCompany(company)))
        .build();
  }

  @Transactional
  @PermissionsAllowed(SCOPE_COMPANY_WRITE)
  @Override
  public Response deleteCompany(UUID id) {
    final UUID profileId = UUID.fromString(jwt.getSubject());
    companiesService.deleteCompany(id, profileId);
    return Response.status(NO_CONTENT).build();
  }
}
