package com.nexabank.customer.presentation.rest;

import com.nexabank.customer.application.dto.command.ChangeCustomerStatusCommand;
import com.nexabank.customer.application.dto.command.RegisterCustomerCommand;
import com.nexabank.customer.application.dto.command.UpdateCustomerCommand;
import com.nexabank.customer.application.dto.query.CustomerSort;
import com.nexabank.customer.application.dto.query.ListCustomersQuery;
import com.nexabank.customer.application.port.in.CustomerUseCases;
import com.nexabank.customer.domain.model.CustomerStatus;
import com.nexabank.customer.presentation.mapper.CustomerResponseMapper;
import com.nexabank.customer.presentation.request.RegisterCustomerRequest;
import com.nexabank.customer.presentation.request.UpdateCustomerRequest;
import com.nexabank.customer.presentation.response.ApiResponse;
import com.nexabank.customer.presentation.response.CustomerListResponse;
import com.nexabank.customer.presentation.response.CustomerResponse;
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
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/v1/customers")
@Tag(name = "Customers", description = "Synthetic customer registration, query, update, and lifecycle endpoints")
@RequiredArgsConstructor
public class CustomerController {
    private final CustomerUseCases useCases;
    private final Clock clock;

    @PostMapping
    @Operation(summary = "Register a synthetic customer", description = "Returns 201 or validation and conflict errors")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Created; Location and ETag headers returned"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "VALIDATION_ERROR"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "CUSTOMER_NUMBER_CONFLICT"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "422", description = "DOMAIN_VALIDATION_ERROR"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "503", description = "SERVICE_UNAVAILABLE")})
    public ResponseEntity<ApiResponse<CustomerResponse>> register(@Valid @RequestBody RegisterCustomerRequest request) {
        var result = useCases.register(new RegisterCustomerCommand(request.fullName()));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(result.id()).toUri();
        return ResponseEntity.created(location).eTag(etag(result.version()))
                .body(ApiResponse.success("Customer successfully created", CustomerResponseMapper.toResponse(result), clock));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get customer by ID", description = "Returns 200 or CUSTOMER_NOT_FOUND")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Customer found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "VALIDATION_ERROR"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "CUSTOMER_NOT_FOUND"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "503", description = "SERVICE_UNAVAILABLE")})
    public ResponseEntity<ApiResponse<CustomerResponse>> getById(@PathVariable UUID id) {
        var result = useCases.getById(id);
        return ResponseEntity.ok().eTag(etag(result.version()))
                .body(ApiResponse.success("Customer retrieved", CustomerResponseMapper.toResponse(result), clock));
    }

    @GetMapping("/by-number/{customerNumber}")
    @Operation(summary = "Get customer by business number", description = "Returns 200 or CUSTOMER_NOT_FOUND")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Customer found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "CUSTOMER_NOT_FOUND"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "422", description = "DOMAIN_VALIDATION_ERROR"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "503", description = "SERVICE_UNAVAILABLE")})
    public ResponseEntity<ApiResponse<CustomerResponse>> getByNumber(@PathVariable String customerNumber) {
        var result = useCases.getByNumber(customerNumber);
        return ResponseEntity.ok().eTag(etag(result.version()))
                .body(ApiResponse.success("Customer retrieved", CustomerResponseMapper.toResponse(result), clock));
    }

    @GetMapping
    @Operation(summary = "List customers", description = "Allowed sort fields: createdAt, fullName, customerNumber, status")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Paged customers"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "VALIDATION_ERROR"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "503", description = "SERVICE_UNAVAILABLE")})
    public ApiResponse<CustomerListResponse> list(@RequestParam(defaultValue = "0") int page,
                                                  @RequestParam(defaultValue = "20") int size,
                                                  @Parameter(example = "createdAt,desc")
                                                  @RequestParam(defaultValue = "createdAt,desc") String sort,
                                                  @RequestParam(required = false) String fullName,
                                                  @RequestParam(required = false) String customerNumber,
                                                  @RequestParam(required = false) CustomerStatus status) {
        var result = useCases.list(new ListCustomersQuery(page, size, parseSort(sort), descending(sort),
                fullName, customerNumber, status));
        return ApiResponse.success("Customers retrieved", CustomerResponseMapper.toResponse(result), clock);
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Update customer name", description = "Requires If-Match header with quoted version; returns 409 if stale")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Customer updated"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "VALIDATION_ERROR"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "CUSTOMER_NOT_FOUND"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "CONCURRENT_MODIFICATION"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "422", description = "DOMAIN_VALIDATION_ERROR"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "503", description = "SERVICE_UNAVAILABLE")})
    public ResponseEntity<ApiResponse<CustomerResponse>> update(@PathVariable UUID id,
            @RequestHeader(HttpHeaders.IF_MATCH) String ifMatch, @Valid @RequestBody UpdateCustomerRequest request) {
        var result = useCases.update(new UpdateCustomerCommand(id, request.fullName(), expectedVersion(ifMatch)));
        return ResponseEntity.ok().eTag(etag(result.version()))
                .body(ApiResponse.success("Customer updated", CustomerResponseMapper.toResponse(result), clock));
    }

    @PostMapping("/{id}/deactivate")
    @Operation(summary = "Deactivate customer", description = "Requires If-Match; returns 409 if stale or already inactive")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Customer inactive"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "VALIDATION_ERROR"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "CUSTOMER_NOT_FOUND"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "CUSTOMER_STATE_CONFLICT or CONCURRENT_MODIFICATION"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "503", description = "SERVICE_UNAVAILABLE")})
    public ResponseEntity<ApiResponse<CustomerResponse>> deactivate(@PathVariable UUID id,
            @RequestHeader(HttpHeaders.IF_MATCH) String ifMatch) {
        var result = useCases.deactivate(new ChangeCustomerStatusCommand(id, expectedVersion(ifMatch)));
        return ResponseEntity.ok().eTag(etag(result.version()))
                .body(ApiResponse.success("Customer deactivated", CustomerResponseMapper.toResponse(result), clock));
    }

    @PostMapping("/{id}/reactivate")
    @Operation(summary = "Reactivate customer", description = "Requires If-Match; returns 409 if stale or already active")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Customer active"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "VALIDATION_ERROR"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "CUSTOMER_NOT_FOUND"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "CUSTOMER_STATE_CONFLICT or CONCURRENT_MODIFICATION"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "503", description = "SERVICE_UNAVAILABLE")})
    public ResponseEntity<ApiResponse<CustomerResponse>> reactivate(@PathVariable UUID id,
            @RequestHeader(HttpHeaders.IF_MATCH) String ifMatch) {
        var result = useCases.reactivate(new ChangeCustomerStatusCommand(id, expectedVersion(ifMatch)));
        return ResponseEntity.ok().eTag(etag(result.version()))
                .body(ApiResponse.success("Customer reactivated", CustomerResponseMapper.toResponse(result), clock));
    }

    private static long expectedVersion(String value) {
        if (value == null || !value.matches("\"[0-9]+\"")) throw new IllegalArgumentException("If-Match must contain a quoted version");
        try { return Long.parseLong(value.substring(1, value.length() - 1)); }
        catch (NumberFormatException ex) { throw new IllegalArgumentException("Invalid If-Match version"); }
    }

    private static String etag(long version) { return "\"" + version + "\""; }

    private static CustomerSort parseSort(String value) {
        String[] parts = value.split(",", -1);
        if (parts.length != 2) throw new IllegalArgumentException("Sort must be field,direction");
        return switch (parts[0]) {
            case "createdAt" -> CustomerSort.CREATED_AT;
            case "fullName" -> CustomerSort.FULL_NAME;
            case "customerNumber" -> CustomerSort.CUSTOMER_NUMBER;
            case "status" -> CustomerSort.STATUS;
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
