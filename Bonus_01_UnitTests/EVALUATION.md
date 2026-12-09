# Java Unit Test Skill Evaluation

## Measurement protocol

The original Commons CSV test suite is the baseline. Each skill revision adds a separate batch of tests to the preceding suite. The results measure cumulative gains from one assistant applying both revisions to this checkout in the same session.

All scored runs use Ubuntu under WSL, OpenJDK 21.0.12.1, Maven 3.9.9, Python 3.12.3, and Java compiler release 8. JaCoCo 0.8.16 reports all production classes. PIT 1.15.8 uses the POM's `org.apache.commons.csv.*` scope, the default mutators, eight workers, and HTML and XML output. The wrapper reuses the assignment's Maven runner and goal sequence, uses the standard WSL Java trust store, and makes test failures fatal.

JaCoCo branch coverage is the root XML counter's covered branches divided by covered plus missed branches. PIT mutation score is the XML count with `detected="true"` divided by all generated mutations. Surefire totals include skipped cases. The build logs and both XML reports are archived by run with a SHA-256 manifest of the compiled production classes.

The first baseline attempt with system Maven 3.8.7 stopped at the Maven enforcer before either report was generated. The checkout requires Maven 3.9 or later. The scored baseline uses the existing Maven 3.9.9 installation. See [the preflight output](evaluation/baseline/maven-3.8.7-preflight.log).

## Results

| Run | JaCoCo branch coverage | PIT mutation score | Surefire total / failures / errors / skipped | Evidence |
| --- | ---: | ---: | ---: | --- |
| Original tests | 889/906 (98.12%) | 884/925 (95.57%) | 1626 / 0 / 0 / 11 | [JaCoCo](evaluation/baseline/jacoco.xml), [PIT](evaluation/baseline/mutations.xml), [build](evaluation/baseline/build.log) |
| v1 | 897/906 (99.01%) | 885/925 (95.68%) | 1636 / 0 / 0 / 11 | [JaCoCo](evaluation/v1/jacoco.xml), [PIT](evaluation/v1/mutations.xml), [build](evaluation/v1/build.log) |
| v2 | 901/906 (99.45%) | 900/925 (97.30%) | 1650 / 0 / 0 / 11 | [JaCoCo](evaluation/v2/jacoco.xml), [PIT](evaluation/v2/mutations.xml), [build](evaluation/v2/build.log) |
| v3 | 901/906 (99.45%) | 904/925 (97.73%) | 1653 / 0 / 0 / 11 | [JaCoCo](evaluation/v3/jacoco.xml), [PIT](evaluation/v3/mutations.xml), [build](evaluation/v3/build.log) |

All four runs have byte-identical manifests for the 21 compiled production class files. The JaCoCo reports list the same 20 classes and the PIT reports contain the same 925 mutation sites in the same 12 classes. PIT counts timeouts as detected. The `KILLED` and `TIMED_OUT` counts were 871 and 13 for baseline, 873 and 12 for v1, 888 and 12 for v2, and 891 and 13 for v3.

## v1

[Full skill text](skill-versions/v1/SKILL.md) · [Test batch](commons-csv/src/test/java/org/apache/commons/csv/CSVBranchCoverageTest.java)

The first pass tested previously missed outcomes such as EOF after a lone CR, failed byte tracking for an unpaired surrogate, an explicit header with empty input, an embedded multi-character delimiter in a streamed field, and trailing Unicode whitespace without leading whitespace. It covered eight more branches. PIT recorded two new `KILLED` results, for a missing escape operation and a negated EOF guard. One unrelated stream mutant moved from `TIMED_OUT` to `SURVIVED`, so the detected total rose by one.

The v1 reports still show nine missed branches and 40 surviving mutants. Several surviving mutants were on paths already exercised by many tests. Existing delimiter-prefix examples reach a match at a positive index, so they cannot distinguish the comparison from a mutant that rejects a match at index zero. Printer tests typically use one calling thread, so the same thread can reenter a lock after an unlock is removed. Existing record tests check the contents of a destination map without checking that the return value is the same map. These cases motivated the stronger input and assertion guidance in v2.

## v2

[Full skill text](skill-versions/v2/SKILL.md) · [Test batch](commons-csv/src/test/java/org/apache/commons/csv/CSVMutationCoverageTest.java) · [Focused test run](evaluation/v2/focused.log) · [Default Maven build](evaluation/v2/default-build.log)

Four more branch outcomes were covered, including EOF after a partial delimiter and format comparisons that differ in leniency settings. Fifteen mutants changed from `SURVIVED` to `KILLED`. Printing a field composed solely of a delimiter prefix detects a changed comparison at index zero. A bounded handoff between threads detects five removed `unlock()` calls. Mixed line endings and UTF-16 byte tracking check state that earlier cases did not distinguish.

PIT still reported survivors at early returns in `Lexer.nextToken` and `CSVRecord.putIn`. The v2 tests asserted identity on nearby paths. The actual mutation sites require a comment marker with no body and a record without a header mapping, respectively. The two trim boundary mutants were in the final selection of the returned object. The v2 tests compared formatted text, which is identical when that selection changes. Those misses motivated the site and observable-contract checks in v3.

## v3 and final selection

[Full skill text](skill-versions/v3/SKILL.md) · [Test batch](commons-csv/src/test/java/org/apache/commons/csv/CSVReturnContractTest.java)

PIT attributed four new `KILLED` results to the three tests in this batch. The early-return tests assert that the lexer returns the supplied token at a bare comment marker and that a headerless record returns the supplied map. The trim test asserts that a non-`String` sequence with no whitespace to remove is returned as the same object. The `CSVPrinter.printHeaders` unlock mutant moved from `KILLED` to `TIMED_OUT` and remained detected.

The remaining five missed branches include defensive switch outcomes and the zero-result path for a positive-length bulk read. Several remaining mutants change unused private return values or alter a hash formula without violating the equality contract. The archived reports retain these cases in the denominators.

v3 matches the highest branch coverage and has the highest PIT score. The final `SKILL.md` is a byte-for-byte copy of the archived v3. [Final skill](SKILL.md)

The final suite also passed the default `mvn -B -ntp` build on a WSL copy of the checkout. Surefire reported 1,642 passing tests, including all 27 new cases, and 11 skips. [Default Maven build](evaluation/v3/default-build.log)

## Reproduce the scored runs

Use a workspace copy in WSL with the stated Java and Maven versions on `PATH`. Keep the original tests in every run. Start with the original suite for `baseline`, add `CSVBranchCoverageTest.java` for `v1`, add `CSVMutationCoverageTest.java` for `v2`, and add `CSVReturnContractTest.java` for `v3`. From the directory containing `generate_reports.py`, run `python3 -Bu evaluation/run_reports.py <run>` with the matching run name. The wrapper prints the Maven commands and saves XML reports and the production class manifest in the matching run directory.
