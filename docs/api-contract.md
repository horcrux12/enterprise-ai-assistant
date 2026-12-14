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

The OpenAPI document is at `/v3/api-docs`, and Swagger UI is at `/swagger-ui/index.html`.
