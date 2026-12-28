import copy
import json
import unittest
from pathlib import Path

from compute.validate_compute import validate_compute


ROOT = Path(__file__).resolve().parents[1]


class ComputeValidationTest(unittest.TestCase):

    def setUp(self):
        self.config = json.loads(
            (ROOT / "compute/compute_config.json").read_text()
        )

        self.network = json.loads(
            (ROOT / "networking/vpc_config.json").read_text()
        )

    def assert_violation(self, config, message):
        errors = validate_compute(config, self.network)

        self.assertTrue(
            any(message in error for error in errors),
            f"Expected {message!r}, got {errors}"
        )

    def test_valid_configuration(self):
        self.assertEqual(
            validate_compute(self.config, self.network),
            []
        )

    def test_public_database_ip(self):
        self.config["instances"][1]["public_ip"] = True
        self.assert_violation(self.config, "public IP")

    def test_unencrypted_volume(self):
        self.config["instances"][1]["volumes"][1][
            "encrypted"
        ] = False

        self.assert_violation(self.config, "encryption required")

    def test_database_volume_deletion(self):
        self.config["instances"][1]["volumes"][1][
            "delete_on_termination"
        ] = True

        self.assert_violation(self.config, "must be retained")

    def test_volume_az_mismatch(self):
        self.config["instances"][1]["volumes"][1]["az"] = "b"
        self.assert_violation(self.config, "EBS AZ mismatch")

    def test_missing_iam_role(self):
        self.config["instances"][0]["iam_role"] = ""
        self.assert_violation(self.config, "IAM role is required")

    def test_imds_v2_not_required(self):
        self.config["instances"][0]["imds_v2_required"] = False
        self.assert_violation(self.config, "IMDSv2")

    def test_wrong_subnet_tier(self):
        self.config["instances"][1]["subnet"] = "app-a"
        self.assert_violation(self.config, "incorrect subnet tier")

    def test_missing_database_volume(self):
        self.config["instances"][1]["volumes"].pop()
        self.assert_violation(self.config, "data volume required")

    def test_invalid_volume_size(self):
        self.config["instances"][0]["volumes"][0]["size_gib"] = 0
        self.assert_violation(self.config, "invalid volume size")


if __name__ == "__main__":
    unittest.main()
