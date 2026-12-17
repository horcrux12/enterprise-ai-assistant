package com.nexabank.transaction.application.dto.result;

public record PageMetadata(int page, int size, long totalElements, int totalPages,
                           boolean hasNext, boolean hasPrevious) {
    public static PageMetadata of(long total, int page, int size) {
        int pages = (int) ((total + size - 1) / size);
        return new PageMetadata(page, size, total, pages, page + 1 < pages, page > 0);
    }
}
