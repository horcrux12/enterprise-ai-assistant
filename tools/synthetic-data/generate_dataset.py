#!/usr/bin/env python3
"""Seedable synthetic dataset generator for ms-customer, ms-account, and ms-transaction."""

from __future__ import annotations

import argparse
from dataclasses import dataclass
from datetime import datetime, timedelta, timezone
from decimal import Decimal
import json
import random
import sys
import urllib.error
import urllib.parse
import urllib.request

SCALE_PRESETS = {
    "small": (100, 150, 10_000),
    "large": (10_000, 15_000, 1_000_000),
}
CURRENCIES = ("USD", "IDR", "SGD", "EUR")
CATEGORIES = ("SALARY", "GROCERIES", "UTILITIES", "TRANSFER", "REFUND", "SUBSCRIPTION")
BASE_TIME = datetime(2026, 1, 1, 0, 0, 0, tzinfo=timezone.utc)


@dataclass(frozen=True)
class AccountPlan:
    index: int
    customer_index: int
    currency: str


@dataclass(frozen=True)
class TransactionPlan:
    account_index: int
    external_ref: str
    direction: str
    amount: Decimal
    currency: str
    occurred_at: str
    category: str


def build_customer_names(seed: int, count: int) -> list[str]:
    return [f"Synthetic Customer {seed}-{i + 1:05d}" for i in range(count)]


def build_account_plans(seed: int, customer_count: int, account_count: int) -> list[AccountPlan]:
    if account_count > 0 and customer_count <= 0:
        raise ValueError("Cannot generate accounts without customers")
    rng = random.Random(seed + 17)
    plans: list[AccountPlan] = []
    for i in range(account_count):
        plans.append(AccountPlan(
            index=i,
            customer_index=i % customer_count,
            currency=rng.choice(CURRENCIES),
        ))
    return plans


def iter_transaction_plans(seed: int, account_plans: list[AccountPlan], tx_count: int):
    if tx_count > 0 and not account_plans:
        raise ValueError("Cannot generate transactions without accounts")
    rng = random.Random(seed + 31)
    account_count = len(account_plans)
    for i in range(tx_count):
        acct = account_plans[i % account_count]
        cents = rng.randint(100, 250_000)
        amount = Decimal(cents) / Decimal(100)
        direction = "CREDIT" if rng.random() < 0.45 else "DEBIT"
        offset_seconds = rng.randint(0, 89 * 24 * 3600)
        occurred_at = (BASE_TIME + timedelta(seconds=offset_seconds)).strftime("%Y-%m-%dT%H:%M:%SZ")
        yield TransactionPlan(
            account_index=acct.index,
            external_ref=f"SYNTH-{seed}-{i + 1:07d}",
            direction=direction,
            amount=amount,
            currency=acct.currency,
            occurred_at=occurred_at,
            category=rng.choice(CATEGORIES),
        )


def compute_sample_account_aggregate(
    seed: int, account_plans: list[AccountPlan], tx_count: int, target_account_index: int = 0
) -> dict[str, str | int]:
    if not account_plans or target_account_index >= len(account_plans):
        return {"count": 0, "credit": "0.00", "debit": "0.00", "net": "0.00"}
    count = 0
    credit = Decimal("0.00")
    debit = Decimal("0.00")
    for tx in iter_transaction_plans(seed, account_plans, tx_count):
        if tx.account_index == target_account_index:
            count += 1
            if tx.direction == "CREDIT":
                credit += tx.amount
            else:
                debit += tx.amount
    return {
        "currency": account_plans[target_account_index].currency,
        "count": count,
        "credit": f"{credit:.2f}",
        "debit": f"{debit:.2f}",
        "net": f"{(credit - debit):.2f}",
    }


def _http_json(method: str, url: str, payload: dict | None = None, timeout: float = 15.0) -> dict:
    data = None if payload is None else json.dumps(payload).encode("utf-8")
    headers = {"Accept": "application/json"}
    if data is not None:
        headers["Content-Type"] = "application/json"
    req = urllib.request.Request(url, data=data, headers=headers, method=method)
    try:
        with urllib.request.urlopen(req, timeout=timeout) as resp:
            return json.loads(resp.read().decode("utf-8"))
    except urllib.error.HTTPError as err:
        body = err.read().decode("utf-8", errors="replace")
        raise RuntimeError(f"HTTP {err.code} from {method} {url}: {body}") from err


def _ensure_customers(customer_url: str, names: list[str]) -> tuple[list[str], int, int]:
    ids: list[str] = []
    created = 0
    reused = 0
    for name in names:
        query = urllib.parse.urlencode({"fullName": name, "size": 20})
        existing = _http_json("GET", f"{customer_url}/api/v1/customers?{query}")
        matched = next(
            (c["id"] for c in existing["data"]["customers"] if c["fullName"] == name),
            None,
        )
        if matched is not None:
            ids.append(matched)
            reused += 1
        else:
            resp = _http_json("POST", f"{customer_url}/api/v1/customers", {"fullName": name})
            ids.append(resp["data"]["id"])
            created += 1
    return ids, created, reused


def _ensure_accounts(
    account_url: str, customer_ids: list[str], plans: list[AccountPlan]
) -> tuple[list[str], int, int]:
    plans_by_customer: dict[int, list[AccountPlan]] = {}
    for plan in plans:
        plans_by_customer.setdefault(plan.customer_index, []).append(plan)

    account_ids = [""] * len(plans)
    created = 0
    reused = 0
    for cust_idx, cust_plans in plans_by_customer.items():
        cid = customer_ids[cust_idx]
        query = urllib.parse.urlencode({"customerId": cid, "size": 100, "sort": "openedAt,asc"})
        existing_list = _http_json("GET", f"{account_url}/api/v1/accounts?{query}")["data"]["accounts"]
        used_existing: set[str] = set()
        for plan in cust_plans:
            matched = next(
                (a["id"] for a in existing_list if a["id"] not in used_existing and a["currency"] == plan.currency),
                None,
            )
            if matched is not None:
                used_existing.add(matched)
                account_ids[plan.index] = matched
                reused += 1
            else:
                resp = _http_json("POST", f"{account_url}/api/v1/accounts", {
                    "customerId": cid,
                    "currency": plan.currency,
                })
                account_ids[plan.index] = resp["data"]["id"]
                created += 1
    return account_ids, created, reused


def _import_transactions(
    transaction_url: str,
    seed: int,
    account_plans: list[AccountPlan],
    account_ids: list[str],
    tx_count: int,
    batch_size: int,
) -> tuple[int, int, list[str]]:
    inserted = 0
    skipped = 0
    sample_refs: list[str] = []
    batch: list[dict] = []

    def flush() -> None:
        nonlocal inserted, skipped
        if not batch:
            return
        resp = _http_json(
            "POST",
            f"{transaction_url}/internal/fixtures/transactions/batch",
            {"items": batch},
            timeout=30.0,
        )
        data = resp["data"]
        inserted += data["inserted"]
        skipped += data["skippedIdempotent"]
        batch.clear()

    for idx, tx in enumerate(iter_transaction_plans(seed, account_plans, tx_count)):
        if idx < 3:
            sample_refs.append(tx.external_ref)
        batch.append({
            "accountId": account_ids[tx.account_index],
            "externalRef": tx.external_ref,
            "direction": tx.direction,
            "amount": float(tx.amount),
            "currency": tx.currency,
            "occurredAt": tx.occurred_at,
            "category": tx.category,
        })
        if len(batch) >= batch_size:
            flush()
    flush()
    return inserted, skipped, sample_refs


def parse_args(argv: list[str] | None = None) -> argparse.Namespace:
    parser = argparse.ArgumentParser(description="Seedable synthetic banking dataset generator")
    parser.add_argument("--scale", choices=tuple(SCALE_PRESETS.keys()), default="small",
                        help="Preset scale: small (100/150/10k) or large (10k/15k/1M)")
    parser.add_argument("--seed", type=int, default=20260201, help="Deterministic RNG seed")
    parser.add_argument("--customers", type=int, default=None, help="Override customer count")
    parser.add_argument("--accounts", type=int, default=None, help="Override account count")
    parser.add_argument("--transactions", type=int, default=None, help="Override transaction count")
    parser.add_argument("--batch-size", type=int, default=500, help="Transaction import batch size (1..1000)")
    parser.add_argument("--dry-run", action="store_true", help="Compute deterministic plan without HTTP writes")
    parser.add_argument("--customer-url", default="http://127.0.0.1:8081")
    parser.add_argument("--account-url", default="http://127.0.0.1:8082")
    parser.add_argument("--transaction-url", default="http://127.0.0.1:8083")
    return parser.parse_args(argv)


def run_generator(args: argparse.Namespace) -> dict:
    if args.batch_size < 1 or args.batch_size > 1000:
        raise ValueError("--batch-size must be between 1 and 1000")
    default_c, default_a, default_t = SCALE_PRESETS[args.scale]
    c_count = default_c if args.customers is None else args.customers
    a_count = default_a if args.accounts is None else args.accounts
    t_count = default_t if args.transactions is None else args.transactions
    if c_count < 0 or a_count < 0 or t_count < 0:
        raise ValueError("Counts must be non-negative")

    names = build_customer_names(args.seed, c_count)
    account_plans = build_account_plans(args.seed, c_count, a_count)
    sample_agg = compute_sample_account_aggregate(args.seed, account_plans, t_count, 0)

    if args.dry_run:
        sample_refs = [tx.external_ref for idx, tx in zip(range(3), iter_transaction_plans(args.seed, account_plans, t_count))]
        return {
            "dryRun": True,
            "seed": args.seed,
            "scale": args.scale,
            "batchSize": args.batch_size,
            "customers": c_count,
            "accounts": a_count,
            "transactions": t_count,
            "sampleCustomerNames": names[:3],
            "sampleExternalRefs": sample_refs,
            "sampleAccount0ExpectedAggregate": sample_agg,
        }

    customer_ids, cust_created, cust_reused = _ensure_customers(args.customer_url.rstrip("/"), names)
    account_ids, acct_created, acct_reused = _ensure_accounts(args.account_url.rstrip("/"), customer_ids, account_plans)
    tx_inserted, tx_skipped, sample_refs = _import_transactions(
        args.transaction_url.rstrip("/"), args.seed, account_plans, account_ids, t_count, args.batch_size
    )

    sample_actual = None
    if account_ids:
        actual_resp = _http_json(
            "GET",
            f"{args.transaction_url.rstrip('/')}/api/v1/transactions/summary?accountId={account_ids[0]}",
        )
        currencies = actual_resp["data"]["currencies"]
        sample_actual = currencies[0] if currencies else {"count": 0}

    return {
        "dryRun": False,
        "seed": args.seed,
        "scale": args.scale,
        "batchSize": args.batch_size,
        "customers": {"requested": c_count, "created": cust_created, "reused": cust_reused},
        "accounts": {"requested": a_count, "created": acct_created, "reused": acct_reused},
        "transactions": {"requested": t_count, "inserted": tx_inserted, "skippedIdempotent": tx_skipped},
        "sampleCustomerNames": names[:3],
        "sampleExternalRefs": sample_refs,
        "sampleAccount0Id": account_ids[0] if account_ids else None,
        "sampleAccount0ExpectedAggregate": sample_agg,
        "sampleAccount0ActualAggregate": sample_actual,
    }


def main(argv: list[str] | None = None) -> int:
    args = parse_args(argv)
    result = run_generator(args)
    print(json.dumps(result, indent=2))
    return 0


if __name__ == "__main__":
    sys.exit(main())
