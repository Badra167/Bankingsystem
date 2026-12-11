"""Run each manual Account mutant against the same passing JUnit suite."""

import argparse
from pathlib import Path
import shutil
import subprocess
import sys
import tempfile
import xml.etree.ElementTree as ET


MUTANTS = Path(__file__).resolve().parent
PROJECT = MUTANTS.parent


def prepare_project(directory):
    directory.mkdir()
    shutil.copy2(PROJECT / "pom.xml", directory)
    shutil.copytree(PROJECT / "src", directory / "src")


def run_tests(directory, maven, selector):
    process = subprocess.run(
        [maven, "--batch-mode", "--quiet", f"-Dtest={selector}", "test"],
        cwd=directory,
        stdout=subprocess.PIPE,
        stderr=subprocess.STDOUT,
        text=True,
        errors="replace",
    )
    executed = set()
    failed = set()
    for report in sorted((directory / "target/surefire-reports").glob("TEST-*.xml")):
        for case in ET.parse(report).getroot().iter("testcase"):
            if case.find("skipped") is not None:
                continue
            test = f"{case.attrib['classname']}#{case.attrib['name']}"
            executed.add(test)
            if case.find("failure") is not None or case.find("error") is not None:
                failed.add(test)

    if not executed or (process.returncode == 0) != (not failed):
        raise RuntimeError(f"Maven did not produce a valid test result:\n{process.stdout}")
    return executed, failed


def run_mutations(maven, selector):
    patches = sorted(MUTANTS.glob("M*.patch"))
    if not patches:
        raise RuntimeError("No mutant patches found.")

    with tempfile.TemporaryDirectory(prefix="banking-mutations-") as folder:
        workspace = Path(folder)
        baseline = workspace / "baseline"
        prepare_project(baseline)
        baseline_tests, baseline_failures = run_tests(baseline, maven, selector)
        if baseline_failures:
            failures = ", ".join(sorted(baseline_failures))
            raise RuntimeError(f"The original Account failed these tests: {failures}")
        print(f"Original Account: {len(baseline_tests)} tests passed ({selector}).", flush=True)

        killed = 0
        for patch in patches:
            variant = workspace / patch.stem
            prepare_project(variant)
            subprocess.run(["git", "apply", "--ignore-space-change", str(patch)], cwd=variant, check=True)
            executed, failed = run_tests(variant, maven, selector)
            if executed != baseline_tests:
                raise RuntimeError(f"{patch.stem} ran a different set of tests from the original Account.")

            if failed:
                killed += 1
                print(f"KILLED   {patch.stem}  ({', '.join(sorted(failed))})", flush=True)
            else:
                print(f"SURVIVED {patch.stem}", flush=True)

    total = len(patches)
    print(f"Mutation score: {killed}/{total} = {killed / total:.2%} ({total - killed} survived)")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--tests", default="WhiteBoxTest", help="Maven Surefire test selector")
    options = parser.parse_args()
    maven = shutil.which("mvn")
    if maven is None or shutil.which("git") is None:
        parser.exit(1, "Mutation run failed: Maven and Git must be on PATH.\n")
    try:
        run_mutations(maven, options.tests)
    except (OSError, RuntimeError, subprocess.CalledProcessError, ET.ParseError) as error:
        print(f"Mutation run failed: {error}", file=sys.stderr)
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main())