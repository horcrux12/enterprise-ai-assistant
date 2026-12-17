# Synthetic Dataset Generator

Deterministic, seedable local fixture generator for Phase 02 (`ms-customer` → `ms-account` → `ms-transaction`). All records use fictional `Synthetic Customer` names and `SYNTH-*` external references with zero real PII.

## Prerequisites

Start the three services locally against isolated databases. Enable the developer-only `local-fixture` profile on `ms-transaction` so `/internal/fixtures/transactions/batch` is available on `127.0.0.1:8083`:

```bash
mvn -f services/ms-customer/pom.xml spring-boot:run
mvn -f services/ms-account/pom.xml spring-boot:run
mvn -f services/ms-transaction/pom.xml spring-boot:run -Dspring-boot.run.profiles=local-fixture
```

## Scale flags

- `--scale small` (default): `100` customers, `150` accounts, `10,000` transactions.
- `--scale large`: `10,000` customers, `15,000` accounts, `1,000,000` transactions (opt-in).
- `--seed <int>`: deterministic seed (default `20260201`). Same seed produces identical names, currency assignments, `externalRef` values, timestamps, amounts, and expected per-account aggregates.
- `--customers`, `--accounts`, `--transactions`: optional integer overrides.
- `--batch-size <1..1000>`: bounded transaction batch size (default `500`).
- `--dry-run`: compute deterministic plan, sample keys, and expected account #0 aggregate without sending HTTP requests.
- `--customer-url`, `--account-url`, `--transaction-url`: local loopback base URLs (defaults `http://127.0.0.1:8081`, `8082`, `8083`).

## Examples

```bash
python3 tools/synthetic-data/generate_dataset.py --dry-run --seed 20260201
python3 tools/synthetic-data/generate_dataset.py --scale small --seed 20260201
python3 tools/synthetic-data/generate_dataset.py --scale large --seed 20260201 --batch-size 500
```

Re-running with the same seed and target databases is idempotent: existing synthetic customers and accounts are reused by deterministic lookup and transactions with matching `externalRef` and payload are skipped without duplication.
