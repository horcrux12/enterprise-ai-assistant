package com.nexabank.transaction.presentation.response;

public record PaginationResponse(int page, int size, long totalElements, int totalPages,
                                 boolean hasNext, boolean hasPrevious) {}
