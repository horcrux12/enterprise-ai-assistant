# Postman Collection

Collection and local environment for all implemented services:

- `nexa-bank-core.postman_collection.json` — Postman Collection v2.1 covering `ms-customer` (`8081`), `ms-account` (`8082`), and `ms-transaction` (`8083`), including Actuator health and `/v3/api-docs` checks.
- `nexa-bank-local.postman_environment.json` — Default loopback base URLs and chained variables.

## Usage

1. Import both JSON files into Postman and select the `Nexa Bank — Local Development` environment.
2. Run **ms-customer → Register Customer**; the test script stores `customerId`, `customerNumber`, and `customerEtag` (`If-Match`) automatically.
3. Run **ms-account → Open Account**; the test script stores `accountId`, `accountNumber`, and `accountEtag` (`If-Match`) automatically.
4. For **ms-transaction → Import Fixture Batch**, start `ms-transaction` with `--spring.profiles.active=local-fixture` (or seed data via `tools/synthetic-data/generate_dataset.py`), then run **List Transactions** to populate `transactionId` and query **Get Transaction by ID** / **Get Transaction Summary**.
