import json
from pathlib import Path


def validate_compute(config, network_config):
    errors = []

    subnets = {
        subnet["name"]: subnet
        for subnet in network_config["subnets"]
    }

    for instance in config["instances"]:
        name = instance["name"]
        role = instance["role"]
        az = instance["az"]

        expected_tier = {
            "application": "application",
            "database": "database"
        }.get(role)

        if expected_tier is None:
            errors.append(f"{name}: unsupported instance role")

        subnet = subnets.get(instance["subnet"])

        if subnet is None:
            errors.append(f"{name}: unknown subnet")
        else:
            if subnet["az"] != az:
                errors.append(f"{name}: subnet AZ mismatch")

            if subnet["tier"] != expected_tier:
                errors.append(f"{name}: incorrect subnet tier")

        if instance.get("public_ip") is not False:
            errors.append(f"{name}: public IP is prohibited")

        if not instance.get("iam_role"):
            errors.append(f"{name}: IAM role is required")

        if instance.get("imds_v2_required") is not True:
            errors.append(f"{name}: IMDSv2 must be required")

        volumes = instance["volumes"]

        if sum(v["purpose"] == "root" for v in volumes) != 1:
            errors.append(f"{name}: exactly one root volume required")

        if role == "database" and not any(
            v["purpose"] == "database-data"
            for v in volumes
        ):
            errors.append(f"{name}: database data volume required")

        for volume in volumes:
            label = f"{name}/{volume['name']}"

            if volume.get("encrypted") is not True:
                errors.append(f"{label}: encryption required")

            if volume["az"] != az:
                errors.append(f"{label}: EBS AZ mismatch")

            size = volume["size_gib"]

            if type(size) is not int or size <= 0:
                errors.append(f"{label}: invalid volume size")

            if volume["purpose"] == "database-data":
                if volume.get("delete_on_termination") is not False:
                    errors.append(
                        f"{label}: database volume must be retained"
                    )

    return errors


def main():
    root = Path(__file__).resolve().parents[1]

    try:
        config = json.loads(
            (root / "compute/compute_config.json").read_text()
        )

        network = json.loads(
            (root / "networking/vpc_config.json").read_text()
        )

        errors = validate_compute(config, network)

    except (OSError, ValueError, KeyError, TypeError) as exc:
        print(f"Configuration error: {exc}")
        return 1

    if errors:
        print("Compute validation FAILED")

        for error in errors:
            print(f"- {error}")

        return 1

    print("Compute validation PASSED")
    print(f"Instances validated: {len(config['instances'])}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
