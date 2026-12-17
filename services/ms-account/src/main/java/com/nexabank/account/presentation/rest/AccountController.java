package com.nexabank.account.presentation.rest;

import com.nexabank.account.application.dto.command.CloseAccountCommand;
import com.nexabank.account.application.dto.command.OpenAccountCommand;
import com.nexabank.account.application.dto.query.AccountSort;
import com.nexabank.account.application.dto.query.ListAccountsQuery;
import com.nexabank.account.application.port.in.AccountUseCases;
import com.nexabank.account.domain.model.AccountStatus;
import com.nexabank.account.presentation.mapper.AccountResponseMapper;
import com.nexabank.account.presentation.request.OpenAccountRequest;
import com.nexabank.account.presentation.response.AccountListResponse;
import com.nexabank.account.presentation.response.AccountResponse;
import com.nexabank.account.presentation.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.time.Clock;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/v1/accounts")
@Tag(name = "Accounts", description = "Synthetic account creation, query, and closure endpoints")
@RequiredArgsConstructor
public class AccountController {
    private final AccountUseCases useCases;
    private final Clock clock;

    @PostMapping
    @Operation(summary = "Open a synthetic account", description = "Validates customer existence via ms-customer and returns 201 with Location and ETag")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Created; Location and ETag headers returned"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "VALIDATION_ERROR"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "CUSTOMER_NOT_FOUND"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "ACCOUNT_NUMBER_CONFLICT"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "422", description = "DOMAIN_VALIDATION_ERROR"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "503", description = "SERVICE_UNAVAILABLE")})
    public ResponseEntity<ApiResponse<AccountResponse>> open(@Valid @RequestBody OpenAccountRequest request) {
        var result = useCases.open(new OpenAccountCommand(request.customerId(), request.currency()));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(result.id()).toUri();
        return ResponseEntity.created(location).eTag(etag(result.version()))
                .body(ApiResponse.success("Account successfully opened", AccountResponseMapper.toResponse(result), clock));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get account by ID", description = "Returns 200 or ACCOUNT_NOT_FOUND")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Account found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "VALIDATION_ERROR"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "ACCOUNT_NOT_FOUND"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "503", description = "SERVICE_UNAVAILABLE")})
    public ResponseEntity<ApiResponse<AccountResponse>> getById(@PathVariable UUID id) {
        var result = useCases.getById(id);
        return ResponseEntity.ok().eTag(etag(result.version()))
                .body(ApiResponse.success("Account retrieved", AccountResponseMapper.toResponse(result), clock));
    }

    @GetMapping
    @Operation(summary = "List accounts", description = "Allowed sort fields: openedAt, accountNumber, currency, status")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Paged accounts"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "VALIDATION_ERROR"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "503", description = "SERVICE_UNAVAILABLE")})
    public ApiResponse<AccountListResponse> list(@RequestParam(defaultValue = "0") int page,
                                                 @RequestParam(defaultValue = "20") int size,
                                                 @Parameter(example = "openedAt,desc")
                                                 @RequestParam(defaultValue = "openedAt,desc") String sort,
                                                 @RequestParam(required = false) UUID customerId,
                                                 @RequestParam(required = false) AccountStatus status) {
        var result = useCases.list(new ListAccountsQuery(page, size, parseSort(sort), descending(sort), customerId, status));
        return ApiResponse.success("Accounts retrieved", AccountResponseMapper.toResponse(result), clock);
    }

    @PostMapping("/{id}/close")
    @Operation(summary = "Close account", description = "Requires If-Match; returns 409 if stale or already closed")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Account closed"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "VALIDATION_ERROR"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "ACCOUNT_NOT_FOUND"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "ACCOUNT_STATE_CONFLICT or CONCURRENT_MODIFICATION"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "503", description = "SERVICE_UNAVAILABLE")})
    public ResponseEntity<ApiResponse<AccountResponse>> close(@PathVariable UUID id,
                                                              @RequestHeader(HttpHeaders.IF_MATCH) String ifMatch) {
        var result = useCases.close(new CloseAccountCommand(id, expectedVersion(ifMatch)));
        return ResponseEntity.ok().eTag(etag(result.version()))
                .body(ApiResponse.success("Account closed", AccountResponseMapper.toResponse(result), clock));
    }

    private static long expectedVersion(String value) {
        if (value == null || !value.matches("\"[0-9]+\"")) {
            throw new IllegalArgumentException("If-Match must contain a quoted version");
        }
        try {
            return Long.parseLong(value.substring(1, value.length() - 1));
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Invalid If-Match version");
        }
    }

    private static String etag(long version) {
        return "\"" + version + "\"";
    }

    private static AccountSort parseSort(String value) {
        String[] parts = value.split(",", -1);
        if (parts.length != 2) throw new IllegalArgumentException("Sort must be field,direction");
        return switch (parts[0]) {
            case "openedAt" -> AccountSort.OPENED_AT;
            case "accountNumber" -> AccountSort.ACCOUNT_NUMBER;
            case "currency" -> AccountSort.CURRENCY;
            case "status" -> AccountSort.STATUS;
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
