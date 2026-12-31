#!/usr/bin/env python3
"""Turns TESTING.md into build/matrix.html, a page for browsing the testing grid. TESTING.md stays the only list to edit."""
import datetime, json, pathlib, re

ROOT = pathlib.Path(__file__).resolve().parent.parent
RELEASE = "0.2.0"
PROOF = json.loads((ROOT / "tools/proof.json").read_text(encoding="utf-8"))
RESULTS = json.loads((ROOT / "internal/test-results.json").read_text()) if (ROOT / "internal/test-results.json").exists() else {}


def check(row, column, square):
    """A green square needs proof: "played" by Andrew, or "auto" with every test in proof.json passing on that build."""
    kind, note = square
    if kind != "done":
        return square
    played, auto = "played" in re.sub(r"not played", "", note), "auto" in note
    if not played and not auto:
        raise SystemExit(f"TESTING.md: ✅ for {row[:60]!r} on {column} says neither auto nor played")
    if auto:
        tests = next((v for k, v in PROOF.items() if row.startswith(k)), None)
        passed = {t for r in RESULTS.get(column, {}).values() for t in r["passed"]}
        missing = [t for t in tests or ["no test listed in tools/proof.json"] if t not in passed]
        if missing:
            print(f"NOT PROVEN: {row[:70]} on {column}: {', '.join(missing)}")
            return ["partly", f"{note}. Not proven: {', '.join(missing)}"]
    return ["done", note, "Played" if played else "Auto"]


def cells(line):
    return [c.strip().replace("`", "") for c in line.strip().strip("|").split("|")]


def state(text):
    """(state, note) for one square."""
    if text in ("–", "-", ""):
        return ["na", ""]
    note = text[1:].lstrip("\ufe0f ").strip()
    if text[0] == "✅":
        # Checked in an older mod version: has to be checked again before this release.
        return ["done" if note.startswith(RELEASE) else "recheck", note]
    known = {"⬜": "todo", "🟡": "partly", "❌": "broken", "⚠": "partly"}
    if text[0] not in known:
        raise SystemExit(f"TESTING.md: don't know the mark in {text!r}")
    return [known[text[0]], note]


def read():
    lines = (ROOT / "TESTING.md").read_text(encoding="utf-8").split("\n")
    groups, mods, title, columns, i = [], [], "", [], 0
    while i < len(lines):
        if lines[i].startswith("#"):
            title = re.sub(r"^#+\s*", "", lines[i])
        if lines[i].startswith("|") and i + 1 < len(lines) and lines[i + 1].startswith("|---"):
            head = cells(lines[i])
            i += 2
            rows = []
            while i < len(lines) and lines[i].startswith("|"):
                row = cells(lines[i])
                if len(row) != len(head):
                    raise SystemExit(f"TESTING.md: {len(row)} cells under {len(head)} columns: {lines[i][:90]}")
                rows.append(row)
                i += 1
            versions = [k for k, h in enumerate(head) if re.match(r"\d+\.\d+", h)]
            if head[0] == "Mark":
                continue
            names = [head[k] for k in versions]
            if columns and names != columns:
                raise SystemExit(f"TESTING.md: '{title}' has other columns than the first table: {names}")
            columns = names
            table = [{"name": r[0], "means": r[1] if versions[0] > 1 else "", "cells": [check(r[0], head[k], state(r[k])) for k in versions]} for r in rows]
            if title == "Other mods":
                mods = table
            else:
                groups.append({"name": re.sub(r"^\d+\.\s*", "", title), "rows": table})
            continue
        i += 1
    return {
        "release": RELEASE, "built": datetime.date.today().strftime("%B %-d, %Y"), "columns": columns, "groups": groups,
        "mods": mods,
    }


data = json.dumps(read(), ensure_ascii=False).replace("<", "\\u003c")
page = (ROOT / "tools/matrix.html").read_text(encoding="utf-8").replace("/*DATA*/null", data)
out = ROOT / "build/matrix.html"
out.parent.mkdir(exist_ok=True)
out.write_text(page, encoding="utf-8")
print(out)
