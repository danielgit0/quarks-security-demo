package com.secure.backend.company.service;

import com.secure.backend.company.model.CompanyCreateDto;
import com.secure.backend.company.model.CompanyDto;
import com.secure.backend.company.model.CompanyUpdateDto;
import com.secure.backend.company.repository.filters.CompanyFilter;
import com.secure.backend.utils.pagination.model.PageResultDto;
import java.util.UUID;

/** The interface Companies service. */
public interface CompaniesService {

  /**
   * Gets companies.
   *
   * @param filter the filter
   * @return the companies
   */
  PageResultDto<CompanyDto> getCompanies(CompanyFilter filter);

  /**
   * Gets company.
   *
   * @param id the id
   * @return the company
   */
  CompanyDto getCompany(UUID id, UUID profileId);

  /**
   * Create company company dto.
   *
   * @param company the company
   * @return the company dto
   */
  CompanyDto createCompany(CompanyCreateDto company);

  /**
   * Update company company dto.
   *
   * @param company the company
   * @return the company dto
   */
  CompanyDto updateCompany(CompanyUpdateDto company);

  /**
   * Delete company.
   *
   * @param id the id
   */
  void deleteCompany(UUID id, UUID profileId);

  void deleteProfileCompany(UUID profileId);
}
