---
name: java-unit-tests
description: Generate or improve Java unit tests for requested classes or behavior using the project's existing test framework and build.
---

# Generate Java unit tests

1. Read the repository instructions, build configuration, target source and neighboring tests. Identify the effective Java version and the test runner. Use existing conventions, fixtures and dependencies.
2. Derive expected behavior from API documentation, invariants and callers. Review existing tests to find gaps. Use available branch and mutation reports to locate code worth examining. Identify what input or state reaches each target path.
3. Pick a compact set of normal, boundary and invalid cases. Consider empty values, missing inputs, optional configuration, and failure paths where the contract distinguishes them. Exercise behavior through the normal entry point.
4. Assert specific outputs, exceptions or effects. For example, when a method rejects an empty list, use a nonempty list to assert the accepted result and an empty list to assert the documented exception. Use deterministic inputs and parameterize cases when they share the same setup and assertion.
5. Add the tests in the existing test tree and run them with the project runner. Run the relevant suite and fix test errors before evaluating changes. When comparing reports, keep the production scope and measurement configuration fixed. Report the commands and actual results.
