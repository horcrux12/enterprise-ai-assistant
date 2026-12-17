package com.nexabank.transaction.presentation.response;

import java.math.BigDecimal;

public record CurrencySummaryResponse(String currency, long count, BigDecimal totalCredit,
                                      BigDecimal totalDebit, BigDecimal netAmount) {}
