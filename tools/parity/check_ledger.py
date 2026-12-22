#!/usr/bin/env python3
"""Checks that the parity ledger covers the whole canonical inventory, and prints the parity score.

Usage: check_ledger.py [--missing]   (--missing lists every row that is not at parity)
"""
import collections
import fnmatch
import sys
from pathlib import Path

DOCS = Path(__file__).resolve().parents[2] / "docs/parity"
STATUSES = ("PRESENT", "PARTIAL", "MISSING", "ADAPT", "NA")


def main():
    inventory = [tuple(l.split("\t")) for l in (DOCS / "canon-inventory.tsv").read_text("utf-8").splitlines()]
    exact, globs, errors = {}, [], []
    for ledger in sorted((DOCS / "ledger").glob("*.tsv")):
        for n, line in enumerate(ledger.read_text("utf-8").splitlines(), 1):
            if not line.strip():
                continue
            cols = line.split("\t")
            where = f"{ledger.name}:{n}"
            if len(cols) != 6 or cols[2] not in STATUSES:
                errors.append(f"{where}: malformed row: {line[:100]}")
                continue
            key = (cols[0], cols[1])
            if "*" in cols[1]:
                globs.append((cols, where))
            elif key in exact:
                errors.append(f"{where}: duplicate of {exact[key][1]}: {key}")
            else:
                exact[key] = (cols, where)

    counts = collections.defaultdict(collections.Counter)
    for key in inventory:
        hit = exact.get(key) or next(
            (g for g in globs if g[0][0] == key[0] and fnmatch.fnmatchcase(key[1], g[0][1])), None)
        if hit is None:
            errors.append(f"not covered: {key[0]}\t{key[1]}")
            continue
        counts[key[0]][hit[0][2]] += 1
        if "--missing" in sys.argv and hit[0][2] in ("PARTIAL", "MISSING", "ADAPT"):
            print("\t".join((key[0], key[1], *hit[0][2:])))

    print(f"{'kind':<14}" + "".join(f"{s:>9}" for s in STATUSES))
    total = collections.Counter()
    for kind, c in sorted(counts.items()):
        total += c
        print(f"{kind:<14}" + "".join(f"{c[s]:>9}" for s in STATUSES))
    print(f"{'total':<14}" + "".join(f"{total[s]:>9}" for s in STATUSES))
    if errors:
        print(f"\n{len(errors)} problem(s):", *errors[:60], sep="\n", file=sys.stderr)
        sys.exit(1)


if __name__ == "__main__":
    main()
