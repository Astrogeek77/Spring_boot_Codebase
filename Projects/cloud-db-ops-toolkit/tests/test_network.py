
import json
import unittest
from pathlib import Path

from networking.validate_network import validate_network


class TestNetwork(unittest.TestCase):

    def setUp(self):
        root = Path(__file__).resolve().parents[1]

        path = root / "networking" / "vpc_config.json"
        self.config = json.loads(path.read_text())

    def subnet(self, name):
        return next(
            s for s in self.config["subnets"]
            if s["name"] == name
        )

    def assert_error(self, expected):
        errors = validate_network(self.config)

        self.assertTrue(
            any(expected in error for error in errors),
            errors
        )

    def test_valid_network(self):
        self.assertEqual(
            validate_network(self.config), []
        )

    def test_overlapping_subnets(self):
        self.subnet("app-a")["cidr"] = "10.0.1.0/24"
        self.assert_error("overlaps")

    def test_subnet_outside_vpc(self):
        self.subnet("db-a")["cidr"] = "10.1.21.0/24"
        self.assert_error("outside VPC CIDR")

    def test_database_internet_route(self):
        self.subnet("db-a")["default_route"] = "igw"
        self.assert_error("incorrect default route")

    def test_missing_nat_route(self):
        self.subnet("app-a")["default_route"] = None
        self.assert_error("incorrect default route")

    def test_public_database_rule(self):
        rules = self.config["security_groups"]["db-sg"]
        rules[0]["source"] = "0.0.0.0/0"
        self.assert_error("unexpected inbound rules")

    def test_missing_database_az(self):
        self.config["subnets"] = [
            s for s in self.config["subnets"]
            if s["name"] != "db-b"
        ]
        self.assert_error("missing required AZ coverage")


if __name__ == "__main__":
    unittest.main()
