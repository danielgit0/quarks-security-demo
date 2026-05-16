package com.secure.backend.utils.pagination.model;

/** The type Pagination dto. */
public record PaginationDto(
    Long totalRecords,
    Integer totalPages,
    Integer previousPage,
    Integer currentPage,
    Integer nextPage) {}
