
import json
from fnmatch import fnmatchcase
from pathlib import Path


def load_policy(path):
    with open(path, encoding="utf-8") as file:
        return json.load(file)


def as_list(value):
    return value if isinstance(value, list) else [value]


def evaluate(policy, action, resource):
    allowed = False

    for statement in policy["Statement"]:

        action_matches = any(
            fnmatchcase(action.lower(), pattern.lower())
            for pattern in as_list(statement["Action"])
        )

        resource_matches = any(
            fnmatchcase(resource, pattern)
            for pattern in as_list(statement["Resource"])
        )

        if not (action_matches and resource_matches):
            continue

        if statement["Effect"] == "Deny":
            return "EXPLICIT_DENY"

        if statement["Effect"] == "Allow":
            allowed = True

    return "ALLOW" if allowed else "IMPLICIT_DENY"


if __name__ == "__main__":
    path = Path(__file__).parent / "../iam/backup-policy.json"
    policy = load_policy(path)

    result = evaluate(
        policy,
        "s3:PutObject",
        "arn:aws:s3:::demo-db-backups/backups/db.sql"
    )

    print(result)
