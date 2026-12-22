
import json
from ipaddress import IPv4Network
from itertools import combinations
from pathlib import Path


def validate_network(config):
    errors = []

    vpc = IPv4Network(config["vpc_cidr"])
    networks = []
    tier_zones = {
        "public": set(),
        "application": set(),
        "database": set()
    }

    for subnet in config["subnets"]:
        name = subnet["name"]
        network = IPv4Network(subnet["cidr"])
        tier = subnet["tier"]
        az = subnet["az"]
        route = subnet["default_route"]

        networks.append((name, network))

        # Check subnet containment
        if not network.subnet_of(vpc):
            errors.append(
                f"{name}: outside VPC CIDR"
            )

        # Check AWS subnet prefix limits
        if not 16 <= network.prefixlen <= 28:
            errors.append(
                f"{name}: invalid AWS subnet size"
            )

        # Check tier-specific routing
        if tier not in tier_zones:
            errors.append(f"{name}: unknown tier")
            continue

        tier_zones[tier].add(az)

        expected_route = {
            "public": "igw",
            "application": f"nat-{az}",
            "database": None
        }[tier]

        if route != expected_route:
            errors.append(
                f"{name}: incorrect default route"
            )

    # Check overlapping CIDR ranges
    for first, second in combinations(networks, 2):
        name_a, net_a = first
        name_b, net_b = second

        if net_a.overlaps(net_b):
            errors.append(
                f"{name_a} overlaps {name_b}"
            )

    # Check availability zone coverage
    for tier, zones in tier_zones.items():
        if not {"a", "b"}.issubset(zones):
            errors.append(
                f"{tier}: missing required AZ coverage"
            )

    # Check intended inbound security policy
    expected_rules = {
        "alb-sg": [
            {
                "protocol": "tcp",
                "port": 443,
                "source": "0.0.0.0/0"
            }
        ],
        "app-sg": [
            {
                "protocol": "tcp",
                "port": 8080,
                "source": "alb-sg"
            }
        ],
        "db-sg": [
            {
                "protocol": "tcp",
                "port": 5432,
                "source": "app-sg"
            }
        ]
    }

    for group, rules in expected_rules.items():
        if config["security_groups"].get(group) != rules:
            errors.append(
                f"{group}: unexpected inbound rules"
            )

    return errors


def main():
    path = Path(__file__).parent / "vpc_config.json"

    try:
        config = json.loads(path.read_text())
        errors = validate_network(config)
    except (OSError, ValueError, KeyError, TypeError) as exc:
        print(f"Configuration error: {exc}")
        return 1

    if errors:
        print("Network validation FAILED")

        for error in errors:
            print(f"- {error}")

        return 1

    print("Network validation PASSED")

    for subnet in config["subnets"]:
        network = IPv4Network(subnet["cidr"])
        usable = network.num_addresses - 5

        print(
            f"{subnet['name']}: "
            f"{network} | {usable} usable IPs"
        )

    return 0


if __name__ == "__main__":
    raise SystemExit(main())
