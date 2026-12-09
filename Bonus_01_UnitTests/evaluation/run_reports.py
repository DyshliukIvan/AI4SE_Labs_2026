"""Run and archive the assignment reports with a fixed measurement configuration."""

import argparse
import hashlib
import shutil
import sys
from pathlib import Path
from xml.etree import ElementTree

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT))

import generate_reports as reports


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("run", choices=("baseline", "v1", "v2", "v3"))
    args = parser.parse_args()
    destination = ROOT / "evaluation" / args.run
    destination.mkdir(exist_ok=True)
    target = reports.PROJECT_DIR / "target"

    reports.check_prerequisites()
    # WSL's standard Java trust store validates Maven Central.
    common = ["-Dcheckstyle.skip=true", "-Dspotbugs.skip=true", "-Dpmd.skip=true"]
    steps = (
        (["clean"], "Clean"),
        (["test", "jacoco:report", "-Dcommons.jacoco.haltOnFailure=false", *common], "Unit tests and JaCoCo"),
        (["test", "-Djacoco.skip=true", *common, "-DoutputFormats=HTML,XML", "-Dthreads=8",
          f"org.pitest:pitest-maven:{reports.PIT_VERSION}:mutationCoverage"], "Unit tests and PIT"),
    )
    for goals, description in steps:
        if not reports.run_maven(goals, description):
            sys.exit(1)

    jacoco = reports.JACOCO_REPORT_DIR / "jacoco.xml"
    pit, = reports.PIT_REPORT_DIR.rglob("mutations.xml")
    branch = ElementTree.parse(jacoco).getroot().find("counter[@type='BRANCH']")
    covered, missed = int(branch.get("covered")), int(branch.get("missed"))
    mutations = ElementTree.parse(pit).getroot().findall("mutation")
    detected = sum(mutation.get("detected") == "true" for mutation in mutations)

    suites = [ElementTree.parse(path).getroot() for path in (target / "surefire-reports").glob("TEST-*.xml")]
    tests, failures, errors, skipped = (sum(int(suite.get(key)) for suite in suites)
                                       for key in ("tests", "failures", "errors", "skipped"))
    if not tests or failures or errors:
        sys.exit("Expected a successful, nonempty unit test suite")

    class_dir = target / "classes"
    classes = [f"{hashlib.sha256(path.read_bytes()).hexdigest()}  {path.relative_to(class_dir)}"
               for path in sorted(class_dir.rglob("*.class"))]
    (destination / "classes.sha256").write_text("\n".join(classes) + "\n", encoding="utf-8")
    shutil.copyfile(jacoco, destination / "jacoco.xml")
    shutil.copyfile(pit, destination / "mutations.xml")
    print(f"JaCoCo branch coverage: {covered}/{covered + missed} ({covered / (covered + missed):.2%})")
    print(f"PIT mutation score: {detected}/{len(mutations)} ({detected / len(mutations):.2%})")
    print(f"Surefire: {tests} tests, {failures} failures, {errors} errors, {skipped} skipped")


if __name__ == "__main__":
    main()
