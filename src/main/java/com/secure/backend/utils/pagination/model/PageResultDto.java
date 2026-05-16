package com.secure.backend.utils.pagination.model;

import java.util.List;

/**
 * The type Page result dto.
 *
 * @param <T> the type parameter
 */
public class PageResultDto<T> {

  /** The Data. */
  public List<T> data;

  /** The Pagination. */
  public PaginationDto pagination;

  /**
   * Instantiates a new Page result dto.
   *
   * @param data the data
   * @param pagination the pagination
   */
  public PageResultDto(final List<T> data, final PaginationDto pagination) {
    this.data = data;
    this.pagination = pagination;
  }
}
