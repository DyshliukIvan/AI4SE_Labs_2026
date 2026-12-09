---
name: java-unit-tests
description: Generate or improve Java unit tests for requested behavior or classes, including turning uncovered branches and surviving mutants into focused regression tests.
---

# Generate Java unit tests

## Establish the test scope

- Read repository instructions, the build configuration, target source, API contracts, callers, and neighboring tests. Use the effective Java release, framework, runner, and conventions of each target module. Preserve the existing suite unless the task calls for replacement.
- Identify what callers can observe and what the existing tests already establish. Use available coverage and mutation reports to prioritize reachable gaps with meaningful effects. If reports are unavailable, derive cases from source decisions, state transitions, and contracts, then run the checks the project supports.

## Derive inputs and assertions together

For each proposed case, identify the setup that reaches the decision, the input that selects the desired behavior, and the observation that should differ if the implementation is wrong. Take the expected value from the contract, a worked example, or an invariant. Use literal expected values for small examples.

For a report-driven test, match the report entry to the class, overload, source line, and specific return, condition, or call. Trace the preceding guards from the entry point. For example, a test of a method's normal return does not exercise a separate early return when an optional mapping is absent. If the branch changes only which object is returned, check identity when the contract promises reuse. Output equality can pass for both objects.

| What the source or report shows | What to exercise and assert |
| --- | --- |
| An uncovered outcome in a compound guard | Hold the other terms at values that let the target term run and affect the decision. For `ready && valid`, keep `ready` true when varying `valid`. Assert the accepted and rejected behavior. Include successive calls when the guard depends on previous state. |
| A changed comparison boundary or loop limit | Find the equality case and check the result there. Use adjacent values where they clarify the threshold. For `count > 10` changed to `count >= 10`, assert `isEligible(10)` is false and `isEligible(11)` is true. For indexing and scans, consider zero, the last valid index, and exact buffer fit. |
| Changed arithmetic, a constant return, or a negated predicate | Choose unequal, non-neutral values or a state that contradicts the mutant's result. Trace the mutated value to something observable, then assert the exact count, value, order, or presence. Include the complementary result if a constant could satisfy the first case. |
| A removed call or a changed return alongside a side effect | Check the observable effect and the return contract. A method that populates and returns a caller-owned map should update its contents and return that same instance. For cleanup or handoff, assert closure, exception identity or suppression, or successful reuse from another caller as applicable. |
| A conversion whose bug may be masked by a later operation | Assert the intermediate public output against a concrete expected value. In a read/write round trip, assert the serialized representation as well as the decoded value when either step could hide a defect in the other. |

Use the normal entry point and the smallest fixture that meets the preconditions. For valid inputs, consider empty, singleton, repeated, and exact-boundary cases where the contract distinguishes them. For invalid inputs, isolate the failing operation and assert the documented exception and any promised state after failure. Use deterministic data, explicit encodings and time zones when relevant, and bounded synchronization for concurrency tests. Prefer existing fixtures and straightforward in-memory inputs or fakes. Parameterize cases with the same setup and oracle.

## Evaluate and refine

1. Run focused tests during development, then run the relevant suite with the project's build. Confirm the new tests are discovered and passing.
2. For measured comparisons, use the same production classes, tool versions, mutators, filters, and report configuration. Record the commands, raw metric counts, and any run failures. Treat unavailable measurements as unavailable.
3. Use a fresh report to distinguish a path that was never reached from a mutant that ran and survived. For the latter, trace both versions to the first observable difference and add an input or strengthen an assertion that exposes it. Verify the target branch or mutation changed status when the report supports that check. If it survives, revisit the guard and the assertion before adding more inputs to the same test.
4. If a valid input cannot reach the branch or a mutation has no observable effect under the contract, record the reason and move to another target. Preserve production behavior and report scope when the task is to improve tests.
