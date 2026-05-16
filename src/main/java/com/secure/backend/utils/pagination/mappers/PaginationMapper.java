package com.secure.backend.utils.pagination.mappers;

import com.demo.backend.model.PaginationResponse;
import com.secure.backend.utils.pagination.model.PaginationDto;
import org.mapstruct.Mapper;

/** The interface Pagination mapper. */
@Mapper(componentModel = "cdi")
public interface PaginationMapper {

  /**
   * To dto pagination dto.
   *
   * @param count the count
   * @param pageCount the page count
   * @param page the page
   * @return the pagination dto
   */
  default PaginationDto toDto(Long count, Integer pageCount, Integer page) {
    return new PaginationDto(count, pageCount, page - 1, page, page + 1);
  }

  /**
   * To response pagination response.
   *
   * @param dto the dto
   * @return the pagination response
   */
  PaginationResponse toResponse(PaginationDto dto);
}
