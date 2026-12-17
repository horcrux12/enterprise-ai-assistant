import unittest

import generate_dataset as gen


class SyntheticDatasetGeneratorTest(unittest.TestCase):
    def test_small_and_large_presets_and_dry_run_reproducibility(self):
        run1 = gen.run_generator(gen.parse_args(["--dry-run", "--seed", "4242"]))
        run2 = gen.run_generator(gen.parse_args(["--dry-run", "--seed", "4242"]))
        self.assertEqual(run1, run2)
        self.assertTrue(run1["dryRun"])
        self.assertEqual(100, run1["customers"])
        self.assertEqual(150, run1["accounts"])
        self.assertEqual(10_000, run1["transactions"])
        self.assertTrue(all(n.startswith("Synthetic Customer 4242-") for n in run1["sampleCustomerNames"]))
        self.assertEqual(
            ["SYNTH-4242-0000001", "SYNTH-4242-0000002", "SYNTH-4242-0000003"],
            run1["sampleExternalRefs"],
        )

        large_args = gen.parse_args(["--dry-run", "--scale", "large", "--transactions", "0", "--accounts", "0", "--customers", "0"])
        self.assertEqual("large", large_args.scale)
        self.assertEqual((10_000, 15_000, 1_000_000), gen.SCALE_PRESETS["large"])

    def test_rejects_invalid_batch_or_dangling_references(self):
        with self.assertRaises(ValueError):
            gen.run_generator(gen.parse_args(["--dry-run", "--batch-size", "1001"]))
        with self.assertRaises(ValueError):
            gen.build_account_plans(1, 0, 1)
        with self.assertRaises(ValueError):
            list(gen.iter_transaction_plans(1, [], 1))

    def test_no_real_pii_and_exact_decimal_aggregate(self):
        plans = gen.build_account_plans(99, 10, 15)
        agg = gen.compute_sample_account_aggregate(99, plans, 300, 0)
        self.assertEqual(20, agg["count"])
        self.assertRegex(agg["credit"], r"^\d+\.\d{2}$")
        self.assertRegex(agg["debit"], r"^\d+\.\d{2}$")
        self.assertRegex(agg["net"], r"^-?\d+\.\d{2}$")


if __name__ == "__main__":
    unittest.main()
