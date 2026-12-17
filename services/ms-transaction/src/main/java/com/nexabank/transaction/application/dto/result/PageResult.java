package com.nexabank.transaction.application.dto.result;

import java.util.List;

public record PageResult<T>(List<T> items, long totalElements, int page, int size) {
    public PageResult {
        items = List.copyOf(items);
    }
}
