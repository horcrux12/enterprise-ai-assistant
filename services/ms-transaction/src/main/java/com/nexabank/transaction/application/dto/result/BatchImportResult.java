package com.nexabank.transaction.application.dto.result;

public record BatchImportResult(int requested, int inserted, int skippedIdempotent) {}
