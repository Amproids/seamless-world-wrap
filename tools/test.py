#!/usr/bin/env python3
"""Runs the automated tests and records what really passed, for tools/matrix.py.

  python3 tools/test.py              after every change: every build, normal settings (about a minute)
  python3 tools/test.py --all        before calling something finished: also the other settings, and builds the jars
  python3 tools/test.py --times 5    looks for tests that only fail sometimes
"""
import argparse, datetime, hashlib, json, pathlib, re, subprocess, sys, time

ROOT = pathlib.Path(__file__).resolve().parent.parent
RESULTS = ROOT / "internal/test-results.json"
# Column in TESTING.md: (gradle task, folder the test server runs in). A new port gets a line here.
BUILDS = {
    "1.21.1 Fabric": (":fabric:runGametest", "fabric/runs/gametest"),
    "1.21.1 NeoForge": (":neoforge:runGameTestServer", "neoforge/runs/gametest"),
}
PROFILES = ["off", "eastwest", "tiny"]


def code_hash():
    """Changes whenever the mod's code, tests or build files do."""
    h = hashlib.sha256()
    files = subprocess.run(["git", "ls-files", "-co", "--exclude-standard", "common", "fabric", "neoforge", "buildSrc", "gradle.properties"],
                           cwd=ROOT, capture_output=True, text=True, check=True).stdout.split("\n")
    for f in sorted(x for x in files if x and (ROOT / x).is_file()):
        h.update(f.encode() + b"\0" + (ROOT / f).read_bytes())
    return h.hexdigest()[:16]


def gradle(tasks, *args):
    log = ROOT / "build/test.log"
    log.parent.mkdir(exist_ok=True)
    with log.open("w") as f:
        code = subprocess.run(["./gradlew", *tasks, "--parallel", "--continue", *args], cwd=ROOT, stdout=f, stderr=subprocess.STDOUT).returncode
    return code, log


def run(profile):
    """{build: (passed test names, problems)}"""
    started = time.time()
    code, log = gradle([t for t, _ in BUILDS.values()], *([f"-PwrapProfile={profile}"] if profile else []))
    out = {}
    for build, (_, folder) in BUILDS.items():
        names, server = ROOT / folder / "tests.txt", ROOT / folder / "logs/latest.log"
        if not names.exists() or names.stat().st_mtime < started or not server.exists():
            errors = re.findall(r".*(?:error:|What went wrong|Mixin.*(?:failed|error)).*", log.read_text(errors="replace"))
            out[build] = (set(), ["didn't start, see build/test.log"] + errors[:5])
            continue
        tests, text, problems = set(names.read_text().split()), server.read_text(errors="replace"), []
        failed = {t for t in tests if re.search(rf"\b{re.escape(t)} failed", text)}
        problems += [m[:300] for m in re.findall(r"\w+ failed at .*", text)]
        done = re.search(r"All (\d+) required tests passed", text)
        if not done and not failed:
            problems.append("stopped before the tests finished")
        if done and int(done[1]) != len(tests):
            problems.append(f"{len(tests)} tests listed but {done[1]} ran")
        if "All dimensions are saved" not in text:
            problems.append("the server didn't close cleanly")
        # Without a clear end we can't tell what passed, so nothing did.
        out[build] = (tests - failed if done or failed else set(), problems)
    if code and not any(p for _, p in out.values()):
        out[next(iter(BUILDS))][1].append("gradle failed, see build/test.log")
    return out


def main():
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("--all", action="store_true")
    ap.add_argument("--times", type=int, default=1)
    a = ap.parse_args()
    old = json.loads(RESULTS.read_text()) if RESULTS.exists() else {}
    before, stamp = code_hash(), datetime.datetime.now().strftime("%Y-%m-%d %H:%M")
    bad, results = [], {}
    for profile in [""] + (PROFILES if a.all else []):
        for n in range(a.times):
            for build, (passed, problems) in run(profile).items():
                label = f"{build}{' ' + profile if profile else ''}"
                print(f"{label}: {len(passed)} passed" + "".join(f"\n  PROBLEM {p}" for p in problems), flush=True)
                bad += [f"{label}: {p}" for p in problems]
                key = profile or "normal"
                entry = results.setdefault(build, {})
                # With --times, a test has to pass every time.
                entry[key] = {"passed": sorted(passed & set(entry[key]["passed"]) if key in entry else passed), "code": before, "when": stamp}
    for build, new in results.items():
        for key, entry in new.items():
            gone = set(old.get(build, {}).get(key, {}).get("passed", [])) - set(entry["passed"])
            if gone:
                bad.append(f"{build} {key}: passed last time, not now: {', '.join(sorted(gone))}")
                print("PROBLEM", bad[-1])
        old.setdefault(build, {}).update(new)
    if a.all:
        code, _ = gradle(["build"])
        print("jars:", "built" if code == 0 else "PROBLEM, see build/test.log")
        bad += ["jars didn't build"] if code else []
    if code_hash() != before:
        bad.append("the code changed during the run, so nothing was recorded")
        print("PROBLEM", bad[-1])
    else:
        RESULTS.parent.mkdir(exist_ok=True)
        RESULTS.write_text(json.dumps(old, indent=1))
    print("\nNOT OK" if bad else "\nALL GOOD")
    sys.exit(bool(bad))


main()
