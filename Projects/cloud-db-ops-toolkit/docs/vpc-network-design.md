# SOPE — AWS Network Architecture

## Objective
Design a secure, highly available network topology for a Spring Boot order processing application backed by PostgreSQL.

## Architecture
- VPC: 10.0.0.0/16
- Two Availability Zones
- Six non-overlapping subnets
- Public Application Load Balancer
- Private application servers
- Isolated PostgreSQL database tier
- Public NAT Gateway per Availability Zone for application egress

## Security
- ALB accepts HTTPS traffic on TCP 443.
- Application servers accept TCP 8080 from the ALB security group.
- PostgreSQL accepts TCP 5432 from the application security group.
- Database subnets have no default internet route.
- IAM authorization and database authentication remain separate security layers.

## Validation
A Python-based configuration validator checks subnet containment, CIDR overlap, subnet sizes, routing conventions, Availability Zone coverage and expected inbound security rules.

Seven automated tests cover valid configuration and six failure scenarios.

Actual test results: Pending local execution.

## Engineering trade-offs
A NAT Gateway per Availability Zone improves availability but increases infrastructure costs. A single NAT Gateway reduces direct gateway costs but introduces an Availability Zone dependency and potentially cross-AZ traffic charges.

## Limitations
This is a local architecture simulation. It does not provision AWS infrastructure or verify actual packet reachability, NAT Gateway placement, network ACLs, outbound security rules, DNS, TLS or database authentication.

## Future enhancements
- Terraform implementation
- S3 VPC gateway endpoint
- VPC Flow Logs
- RDS deployment and recovery testing
- Infrastructure validation in CI/CD