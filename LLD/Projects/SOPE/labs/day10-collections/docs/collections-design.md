# SOPE — Collection-Based Shopping Cart

## Objective

Implement an in-memory shopping cart using Java 17 collections, immutable domain objects and reliable business identity.

## Design decisions

- HashMap provides SKU-based product catalog lookup.
- LinkedHashMap preserves cart insertion order and prevents duplicate SKU mappings.
- Product equality and hash code depend on immutable SKU identity.
- CartItem is an immutable record.
- BigDecimal is used for monetary calculations.
- List.copyOf provides an unmodifiable snapshot of cart items.
- Adding additional units preserves the initially captured unit price.

## Failure experiments

The lab demonstrates hash collisions, logical equality, HashSet uniqueness and mutable-key lookup failures.

## Verification

- Application total: Expected ₹68,500.
- Automated tests: Target 10/10.
- Hash experiments: Pending execution.

Update this section with actual execution results.

## Known limitations

The implementation is single-threaded and in-memory. It does not provide database persistence, distributed inventory coordination, real payment processing, checkout repricing or transactional guarantees.

## Future enhancements

Integrate the domain model with REST APIs, PostgreSQL persistence, JPA, transaction management and inventory reservation.