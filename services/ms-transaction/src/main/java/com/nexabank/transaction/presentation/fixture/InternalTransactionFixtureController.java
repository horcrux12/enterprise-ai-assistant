package com.nexabank.transaction.presentation.fixture;

import com.nexabank.transaction.application.dto.command.ImportTransactionBatchCommand;
import com.nexabank.transaction.application.dto.command.ImportTransactionCommand;
import com.nexabank.transaction.application.dto.result.BatchImportResult;
import com.nexabank.transaction.application.port.in.TransactionUseCases;
import com.nexabank.transaction.domain.model.TransactionDirection;
import com.nexabank.transaction.presentation.response.ApiResponse;
import io.swagger.v3.oas.annotations.Hidden;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Profile("local-fixture")
@Hidden
@RequestMapping("/internal/fixtures/transactions")
@RequiredArgsConstructor
public class InternalTransactionFixtureController {
    private final TransactionUseCases useCases;
    private final Clock clock;

    @PostMapping("/batch")
    public ApiResponse<BatchImportResult> importBatch(@Valid @RequestBody FixtureBatchRequest request) {
        var commands = request.items().stream()
                .map(item -> new ImportTransactionCommand(
                        item.accountId(),
                        item.externalRef(),
                        item.direction(),
                        item.amount(),
                        item.currency(),
                        item.occurredAt(),
                        item.category()))
                .toList();
        return ApiResponse.success("Fixture batch imported",
                useCases.importFixtureBatch(new ImportTransactionBatchCommand(commands)), clock);
    }

    public record FixtureBatchRequest(
            @NotEmpty @Size(max = 1000) List<@Valid FixtureTransactionItem> items) {}

    public record FixtureTransactionItem(
            @NotNull UUID accountId,
            @NotBlank @Size(max = 64) String externalRef,
            @NotNull TransactionDirection direction,
            @NotNull @Positive BigDecimal amount,
            @NotBlank @Size(min = 3, max = 3) String currency,
            @NotNull Instant occurredAt,
            @NotBlank @Size(max = 64) String category) {}
}
