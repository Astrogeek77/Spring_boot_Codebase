# EC2 and EBS Compute Architecture

## Objective
Validate infrastructure configurations before deployment.

## Architecture
- Private application and database instances.
- Encrypted EBS volumes.
- Independent database storage lifecycle.
- IAM instance roles and IMDSv2.

## Validation Rules
Document each implemented infrastructure rule.

## Verification Results
Record actual test counts and observed output.

## Engineering Trade-offs
Compare EC2 with RDS and gp3 with io2.

## Limitations
- Local configuration simulation.
- No AWS resource provisioning.
- No live IAM permission validation.
- No actual backup or failover verification.

## Future Enhancements
- Terraform integration.
- AWS API-based compliance checks.
- RDS architecture.
- CI/CD policy enforcement.