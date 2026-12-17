package com.nexabank.transaction.application.dto.result;

import java.math.BigDecimal;

public record CurrencySummaryResult(String currency, long count, BigDecimal totalCredit,
                                    BigDecimal totalDebit, BigDecimal netAmount) {}
