package com.nexabank.transaction.presentation.rest;

import com.nexabank.transaction.application.dto.query.ListTransactionsQuery;
import com.nexabank.transaction.application.dto.query.TransactionSort;
import com.nexabank.transaction.application.dto.query.TransactionSummaryQuery;
import com.nexabank.transaction.application.port.in.TransactionUseCases;
import com.nexabank.transaction.presentation.mapper.TransactionResponseMapper;
import com.nexabank.transaction.presentation.response.ApiResponse;
import com.nexabank.transaction.presentation.response.TransactionListResponse;
import com.nexabank.transaction.presentation.response.TransactionResponse;
import com.nexabank.transaction.presentation.response.TransactionSummaryResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.Clock;
import java.time.Instant;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/transactions")
@Tag(name = "Transactions", description = "Read-only synthetic transaction history and summary endpoints")
@RequiredArgsConstructor
public class TransactionController {
    private final TransactionUseCases useCases;
    private final Clock clock;

    @GetMapping("/{id}")
    @Operation(summary = "Get transaction by ID", description = "Returns 200 or TRANSACTION_NOT_FOUND")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Transaction found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "VALIDATION_ERROR"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "ACCESS_DENIED"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "TRANSACTION_NOT_FOUND or ACCOUNT_NOT_FOUND"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "503", description = "SERVICE_UNAVAILABLE")})
    public ApiResponse<TransactionResponse> getById(@PathVariable UUID id) {
        return ApiResponse.success("Transaction retrieved",
                TransactionResponseMapper.toResponse(useCases.getById(id)), clock);
    }

    @GetMapping
    @Operation(summary = "List account transactions", description = "Bounded half-open UTC range [from, to). Allowed sort fields: occurredAt, amount, externalRef, category")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Paged transactions"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "VALIDATION_ERROR"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "ACCESS_DENIED"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "ACCOUNT_NOT_FOUND"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "503", description = "SERVICE_UNAVAILABLE")})
    public ApiResponse<TransactionListResponse> list(
            @RequestParam UUID accountId,
            @RequestParam(required = false) Instant from,
            @RequestParam(required = false) Instant to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @Parameter(example = "occurredAt,desc")
            @RequestParam(defaultValue = "occurredAt,desc") String sort) {
        var result = useCases.list(new ListTransactionsQuery(
                page, size, parseSort(sort), descending(sort), accountId, from, to));
        return ApiResponse.success("Transactions retrieved", TransactionResponseMapper.toResponse(result), clock);
    }

    @GetMapping("/summary")
    @Operation(summary = "Summarize account transactions by currency", description = "Per-currency count, credit, debit, and net over half-open UTC range [from, to)")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Per-currency summary"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "VALIDATION_ERROR"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "ACCESS_DENIED"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "ACCOUNT_NOT_FOUND"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "503", description = "SERVICE_UNAVAILABLE")})
    public ApiResponse<TransactionSummaryResponse> summary(
            @RequestParam UUID accountId,
            @RequestParam(required = false) Instant from,
            @RequestParam(required = false) Instant to) {
        var result = useCases.summarize(new TransactionSummaryQuery(accountId, from, to));
        return ApiResponse.success("Transaction summary retrieved", TransactionResponseMapper.toResponse(result), clock);
    }

    private static TransactionSort parseSort(String value) {
        String[] parts = value.split(",", -1);
        if (parts.length != 2) throw new IllegalArgumentException("Sort must be field,direction");
        return switch (parts[0]) {
            case "occurredAt" -> TransactionSort.OCCURRED_AT;
            case "amount" -> TransactionSort.AMOUNT;
            case "externalRef" -> TransactionSort.EXTERNAL_REF;
            case "category" -> TransactionSort.CATEGORY;
            default -> throw new IllegalArgumentException("Unsupported sort field");
        };
    }

    private static boolean descending(String value) {
        String direction = value.split(",", -1)[1];
        if (direction.equalsIgnoreCase("desc")) return true;
        if (direction.equalsIgnoreCase("asc")) return false;
        throw new IllegalArgumentException("Unsupported sort direction");
    }
}
