package com.nexabank.account.presentation.response;

public record PaginationResponse(int page, int size, long totalElements, int totalPages,
                                 boolean hasNext, boolean hasPrevious) {}
