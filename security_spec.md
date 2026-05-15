# Security Specification for Ksheera-Sagara

## 1. Data Invariants
- A MilkSlip must belong to the authenticated user (`userId == request.auth.uid`).
- An Expense must belong to the authenticated user.
- A Cow must belong to the authenticated user.
- MilkSlips, Expenses, and Cows can only be read/written by their owner.
- `liters` and `amount` must be positive numbers.
- `category` for Expense must be one of the pre-defined enums.
- Users cannot modify their `userId` once set.

## 2. The "Dirty Dozen" Payloads (Attacks)
1. **Identity Spoofing**: Attempt to create a MilkSlip with `userId` of another user.
2. **Orphaned Write**: Attempt to create a MilkSlip for a user that doesn't exist (path-wise).
3. **Ghost Field**: Attempt to update a Cow with a `isVerified: true` field.
4. **Negative Value**: Attempt to create an Expense with `amount: -100`.
5. **ID Poisoning**: Attempt to use 2KB junk string as `slipId`.
6. **State Shortcut**: (Not applicable here as much, but maybe status transitions for Cow).
7. **PII Leak**: Attempt to list all users' profiles.
8. **Resource Exhaustion**: Use extremely long strings for `description`.
9. **Timestamp Spoof**: Send a manual `createdAt` string instead of Server Timestamp.
10. **Admin Escalation**: Attempt to set `isAdmin: true` on user profile.
11. **Cross-User Migration**: Attempt to move a Cow from User A to User B by changing `userId`.
12. **Bypass Query**: Attempt to list all milk slips without a `where` clause on `userId`.

## 3. Test Runner (Draft)
Verification that all above payloads return PERMISSION_DENIED.
(Rules implementation will handle these).
