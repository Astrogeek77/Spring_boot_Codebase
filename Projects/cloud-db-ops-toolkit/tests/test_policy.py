
import unittest
from pathlib import Path

from policy_simulator import load_policy, evaluate


class TestBackupPolicy(unittest.TestCase):

    @classmethod
    def setUpClass(cls):
        root = Path(__file__).resolve().parents[1]

        cls.policy = load_policy(
            root / "iam/backup-policy.json"
        )

        cls.backup = (
            "arn:aws:s3:::demo-db-backups/backups/db.sql"
        )

        cls.report = (
            "arn:aws:s3:::demo-db-backups/reports/report.csv"
        )

    def test_upload_backup(self):
        self.assertEqual(
            evaluate(self.policy, "s3:PutObject", self.backup),
            "ALLOW"
        )

    def test_read_backup(self):
        self.assertEqual(
            evaluate(self.policy, "s3:GetObject", self.backup),
            "IMPLICIT_DENY"
        )

    def test_upload_report(self):
        self.assertEqual(
            evaluate(self.policy, "s3:PutObject", self.report),
            "IMPLICIT_DENY"
        )

    def test_delete_backup(self):
        self.assertEqual(
            evaluate(self.policy, "s3:DeleteObject", self.backup),
            "EXPLICIT_DENY"
        )

    def test_delete_backup_version(self):
        self.assertEqual(
            evaluate(
                self.policy,
                "s3:DeleteObjectVersion",
                self.backup
            ),
            "EXPLICIT_DENY"
        )


if __name__ == "__main__":
    unittest.main()
