# Database Backup Worker — Security Design

## Objective
Design a least-privilege authorization model for a database backup worker uploading synthetic database backups to Amazon S3.

## Architecture
EC2 Backup Worker → IAM Role → S3 Backup Prefix

## Security Decisions
- Use IAM roles and temporary credentials instead of permanent access keys.
- Permit uploads only within the backups/ prefix.
- Explicitly deny backup object and version deletion.
- Deny other operations by default within the modeled policy.
- Separate backup creation from backup restoration responsibilities.

## Production Considerations
- Enable S3 Versioning and evaluate Object Lock requirements.
- Use unique backup object names and conditional writes where appropriate.
- Enforce encryption and evaluate KMS permissions.
- Monitor relevant S3 data events using CloudTrail when configured.
- Periodically verify backup integrity and restoration capability.

## Validation
Five automated tests cover upload, read, unauthorized prefix access, object deletion and version deletion.

Actual test execution status: Pending.

## Limitations
This project uses a simplified local IAM policy simulator. It does not provision AWS infrastructure or validate the complete AWS authorization process.

## Cost
No AWS resources are provisioned during this local exercise.