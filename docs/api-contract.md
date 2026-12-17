# Customer API contract

Base URL: `http://localhost:8081/api/v1/customers`. This local development API has no authentication; do not expose it publicly. All values below are synthetic.

| Method | Path | Success | Common errors |
|---|---|---:|---|
| POST | `/api/v1/customers` | 201 | 400, 409, 422, 503 |
| GET | `/api/v1/customers/{id}` | 200 | 400, 404, 503 |
| GET | `/api/v1/customers/by-number/{customerNumber}` | 200 | 404, 422, 503 |
| GET | `/api/v1/customers` | 200 | 400, 503 |
| PATCH | `/api/v1/customers/{id}` | 200 | 400, 404, 409, 422, 503 |
| POST | `/api/v1/customers/{id}/deactivate` | 200 | 400, 404, 409, 503 |
| POST | `/api/v1/customers/{id}/reactivate` | 200 | 400, 404, 409, 503 |

Register and rename requests accept JSON `{ "fullName": "Synthetic Customer" }`. Names are trimmed, required, and limited to 150 characters. Registration returns `Location: /api/v1/customers/{id}` and `ETag: "0"` (or the current numeric version). For all three write operations on an existing customer, send the last ETag as the `If-Match` header, for example `If-Match: "0"`. Successful writes return a new ETag. Stale versions return 409 `CONCURRENT_MODIFICATION`.

List parameters: `page` defaults to 0, `size` defaults to 20 and is capped at 100, `sort` defaults to `createdAt,desc`. Allowed sort fields are `createdAt`, `fullName`, `customerNumber`, and `status`; directions are `asc` or `desc`. Optional filters are `fullName` (case-insensitive substring), `customerNumber` (exact), and `status` (`ACTIVE` or `INACTIVE`). Ordering always uses ID as a tie-breaker.

Success responses use `{ "success": true, "code": "SUCCESS", "message": "...", "data": ..., "timestamp": "...Z" }`. Customer data contains `id`, `customerNumber`, `fullName`, `status`, `createdAt`, `updatedAt`, and `version`. The list response places `customers` and `pagination` inside `data`. Pagination contains `page`, `size`, `totalElements`, `totalPages`, `hasNext`, and `hasPrevious`.

Errors use the same envelope with `success: false`. Validation errors may include a field-to-message map in `data`; all other errors use `data: null`. Codes: `VALIDATION_ERROR` (400), `CUSTOMER_NOT_FOUND` (404), `CUSTOMER_NUMBER_CONFLICT`, `CUSTOMER_STATE_CONFLICT`, `CONCURRENT_MODIFICATION` (409), `DOMAIN_VALIDATION_ERROR` (422), `INTERNAL_SERVER_ERROR` (500), and `SERVICE_UNAVAILABLE` (503). Database statements and internal exception details are never returned.

Example:

```bash
curl -i -X POST http://localhost:8081/api/v1/customers \
  -H 'Content-Type: application/json' \
  -d '{"fullName":"Synthetic Customer"}'
```

The generated OpenAPI document at `/v3/api-docs` documents all seven customer endpoints, common error responses, and the `CustomerResponse`, `CustomerListResponse`, and `PaginationResponse` schemas. The customer schema represents the ID as a UUID, timestamps as date-times, and the optimistic lock version as an integer. Swagger UI is available at `/swagger-ui/index.html`.

## Account API contract (`ms-account`, port `8082`)

Base URL: `http://localhost:8082/api/v1/accounts`. OpenAPI: `/v3/api-docs`; Swagger UI: `/swagger-ui/index.html`.

| Method | Path | Success | Common errors |
|---|---|---:|---|
| POST | `/api/v1/accounts` | 201 | 400, 404, 409, 422, 503 |
| GET | `/api/v1/accounts/{id}` | 200 | 400, 404, 503 |
| GET | `/api/v1/accounts` | 200 | 400, 503 |
| POST | `/api/v1/accounts/{id}/close` | 200 | 400, 404, 409, 503 |

- `POST /api/v1/accounts` accepts `{ "customerId": "<uuid>", "currency": "USD" }`, verifies customer existence in `ms-customer` (returning `404 CUSTOMER_NOT_FOUND` if absent or `503 SERVICE_UNAVAILABLE` if unreachable), and returns `201` with `Location` and `ETag`.
- `GET /api/v1/accounts` supports `page` (0), `size` (20, max 100), `sort` (`openedAt,desc`; allowed: `openedAt`, `accountNumber`, `currency`, `status`), optional `customerId` and `status` (`OPEN` / `CLOSED`) filters, and ascending `id` tie-breaking.
- `POST /api/v1/accounts/{id}/close` requires `If-Match: "<version>"`. Closed accounts cannot reopen or close twice (`409 ACCOUNT_STATE_CONFLICT`); stale versions return `409 CONCURRENT_MODIFICATION`.

## Transaction API contract (`ms-transaction`, port `8083`)

Base URL: `http://localhost:8083/api/v1/transactions`. OpenAPI: `/v3/api-docs`; Swagger UI: `/swagger-ui/index.html`. No public write endpoint is exposed (`POST /api/v1/transactions` returns `405 METHOD_NOT_ALLOWED`).

| Method | Path | Success | Common errors |
|---|---|---:|---|
| GET | `/api/v1/transactions/{id}` | 200 | 400, 403, 404, 503 |
| GET | `/api/v1/transactions` | 200 | 400, 403, 404, 503 |
| GET | `/api/v1/transactions/summary` | 200 | 400, 403, 404, 503 |

- `GET /api/v1/transactions` requires `accountId` and optional half-open UTC bounds `from` (inclusive) and `to` (exclusive), `page` (0), `size` (20, max 100), and `sort` (`occurredAt,desc`; allowed: `occurredAt`, `amount`, `externalRef`, `category`) with ascending `id` tie-breaking.
- `GET /api/v1/transactions/summary` requires `accountId` and optional half-open UTC bounds `from`/`to`, returning exact `BigDecimal` per-currency `count`, `totalCredit`, `totalDebit`, and `netAmount` (or an empty `currencies` array when no rows match).
- Both `list` and `summary` validate account existence via `ms-account` (`404 ACCOUNT_NOT_FOUND` or `503 SERVICE_UNAVAILABLE`) and invoke `AccountAccessPolicy` (`403 ACCESS_DENIED` hook for Phase 03).
