#!/usr/bin/env python3
"""
Validates and compiles Sharh seed data into app/src/main/assets/sharh_seed.json.
Fails loudly (exit code 1) if any record lacks a valid sourceId in sources_manifest.json,
references an unknown poemId, or uses an invalid reviewStatus.
Also prints a per-book Sharh coverage report across the bundled Kulliyat.
"""

import argparse
import csv
import json
import sys
from collections import defaultdict
from pathlib import Path

ALLOWED_REVIEW_STATUSES = {"draft", "needs_review", "reviewed", "scholar_approved"}
ALLOWED_LANGUAGES = {"URDU", "PERSIAN", "EN"}


def load_manifest_ids(manifest_path: Path) -> set[str]:
    if not manifest_path.exists():
        print(f"ERROR: Manifest file not found: {manifest_path}", file=sys.stderr)
        sys.exit(1)
    data = json.loads(manifest_path.read_text(encoding="utf-8"))
    datasets = data.get("datasets", [])
    ids = {d["id"] for d in datasets if isinstance(d, dict) and d.get("id")}
    if not ids:
        print(f"ERROR: No dataset IDs found in {manifest_path}", file=sys.stderr)
        sys.exit(1)
    return ids


def load_kulliyat_poems(kulliyat_path: Path) -> dict[str, dict]:
    if not kulliyat_path.exists():
        print(f"ERROR: Kulliyat corpus not found: {kulliyat_path}", file=sys.stderr)
        sys.exit(1)
    poems = {}
    with kulliyat_path.open("r", encoding="utf-8") as f:
        for line in f:
            if line.startswith("P\t"):
                cols = line.rstrip("\n").split("\t")
                if len(cols) >= 8:
                    poem_id = cols[1]
                    poems[poem_id] = {
                        "id": poem_id,
                        "language": cols[2],
                        "bookUrdu": cols[6],
                        "titleUrdu": cols[4],
                        "verseCount": 0,
                    }
            elif line.startswith("V\t"):
                cols = line.rstrip("\n").split("\t")
                if len(cols) >= 3:
                    # Find poem id from previous poem or verse id pattern
                    pass
    # Second pass counting verses per poem cleanly
    current_pid = None
    with kulliyat_path.open("r", encoding="utf-8") as f:
        for line in f:
            if line.startswith("P\t"):
                cols = line.rstrip("\n").split("\t")
                current_pid = cols[1] if len(cols) >= 2 else None
            elif line.startswith("V\t") and current_pid in poems:
                poems[current_pid]["verseCount"] += 1
    return poems


def csv_to_seed(csv_path: Path) -> dict:
    entries = []
    with csv_path.open("r", encoding="utf-8-sig", newline="") as f:
        reader = csv.DictReader(f)
        for idx, row in enumerate(reader, start=2):
            poem_id = (row.get("poem_id") or "").strip()
            if not poem_id:
                continue
            couplet_idx = int((row.get("couplet_index") or "-1").strip())
            source_id = (row.get("source_id") or "").strip()
            review_status = (row.get("review_status") or "needs_review").strip()
            lang = (row.get("language") or "URDU").strip()
            entry_id = f"{poem_id}_c{couplet_idx}_{source_id}" if couplet_idx >= 0 else f"{poem_id}_overview_{source_id}"

            word_notes = json.loads(row.get("word_notes_json") or "[]")
            quran_refs = json.loads(row.get("quranic_refs_json") or "[]")
            hist_refs = json.loads(row.get("historical_refs_json") or "[]")
            concept_ids = [c.strip() for c in (row.get("concept_ids") or "").split("|") if c.strip()]

            entries.append({
                "id": entry_id,
                "poemId": poem_id,
                "coupletIndex": couplet_idx,
                "language": lang,
                "mafhoom": (row.get("mafhoom") or "").strip(),
                "tashreeh": (row.get("tashreeh") or "").strip(),
                "background": (row.get("background") or "").strip(),
                "words": word_notes,
                "quranicRefs": quran_refs,
                "historicalRefs": hist_refs,
                "conceptIds": concept_ids,
                "sourceId": source_id,
                "authorLabel": (row.get("author_label") or "").strip(),
                "reviewStatus": review_status,
            })
    return {"schemaVersion": 1, "quranRefs": [], "entries": entries}


def validate_seed(seed: dict, valid_sources: set[str], poems: dict[str, dict]) -> list[str]:
    errors = []
    if not isinstance(seed, dict):
        return ["Root JSON must be an object."]

    quran_refs = seed.get("quranRefs", [])
    if not isinstance(quran_refs, list):
        errors.append("'quranRefs' must be a list.")
    else:
        for i, qr in enumerate(quran_refs):
            src = (qr.get("sourceId") or "").strip()
            if not src or src not in valid_sources:
                errors.append(f"quranRefs[{i}] has missing/unknown sourceId: '{src}'")
            if not qr.get("arabicText") or not qr.get("surah") or not qr.get("ayah"):
                errors.append(f"quranRefs[{i}] is missing surah, ayah, or arabicText.")

    entries = seed.get("entries")
    if not isinstance(entries, list):
        errors.append("'entries' must be a list.")
        return errors

    seen_ids = set()
    for i, entry in enumerate(entries):
        if not isinstance(entry, dict):
            errors.append(f"entries[{i}] must be an object.")
            continue
        eid = (entry.get("id") or "").strip()
        if not eid:
            errors.append(f"entries[{i}] missing 'id'.")
        elif eid in seen_ids:
            errors.append(f"Duplicate entry id: '{eid}'.")
        seen_ids.add(eid)

        source_id = (entry.get("sourceId") or "").strip()
        if not source_id:
            errors.append(f"Entry '{eid or i}' rejected: missing 'sourceId'.")
        elif source_id not in valid_sources:
            errors.append(f"Entry '{eid or i}' rejected: unknown sourceId '{source_id}'.")

        poem_id = (entry.get("poemId") or "").strip()
        if poem_id not in poems:
            errors.append(f"Entry '{eid or i}' references unknown poemId '{poem_id}'.")

        couplet_index = entry.get("coupletIndex")
        if not isinstance(couplet_index, int) or couplet_index < -1:
            errors.append(f"Entry '{eid or i}' has invalid coupletIndex '{couplet_index}'.")

        review_status = (entry.get("reviewStatus") or "").strip()
        if review_status not in ALLOWED_REVIEW_STATUSES:
            errors.append(
                f"Entry '{eid or i}' has invalid reviewStatus '{review_status}'. "
                f"Allowed: {sorted(ALLOWED_REVIEW_STATUSES)}"
            )

        lang = (entry.get("language") or "").strip()
        if lang not in ALLOWED_LANGUAGES:
            errors.append(f"Entry '{eid or i}' has invalid language '{lang}'.")

        words = entry.get("words", [])
        if not isinstance(words, list):
            errors.append(f"Entry '{eid or i}' field 'words' must be a list.")
        else:
            for j, w in enumerate(words):
                if not isinstance(w, dict) or not w.get("word") or not w.get("meaning"):
                    errors.append(f"Entry '{eid or i}' words[{j}] missing 'word' or 'meaning'.")

    return errors


def print_coverage_report(seed: dict, poems: dict[str, dict]) -> None:
    covered_poems = set()
    covered_couplets = defaultdict(set)
    book_totals = defaultdict(int)
    book_covered = defaultdict(set)
    status_counts = defaultdict(int)

    for p in poems.values():
        book_totals[p["bookUrdu"]] += 1

    for entry in seed.get("entries", []):
        pid = entry["poemId"]
        covered_poems.add(pid)
        book_urdu = poems[pid]["bookUrdu"]
        book_covered[book_urdu].add(pid)
        status_counts[entry["reviewStatus"]] += 1
        if entry["coupletIndex"] >= 0:
            covered_couplets[pid].add(entry["coupletIndex"])

    print(f"Validated {len(seed.get('entries', []))} sharh entries across {len(covered_poems)}/{len(poems)} poems.")
    print("Review statuses:", dict(status_counts))
    print("\nPer-book Sharh coverage:")
    for book, total in sorted(book_totals.items()):
        cov = len(book_covered[book])
        pct = (cov / total * 100.0) if total else 0.0
        print(f"  - {book}: {cov}/{total} poems ({pct:.2f}%)")


def main() -> None:
    repo_root = Path(__file__).resolve().parent.parent
    parser = argparse.ArgumentParser(description="Validate & build sharh_seed.json with manifest verification.")
    parser.add_argument(
        "--input",
        default=str(repo_root / "app/src/main/assets/sharh_seed.json"),
        help="Input .json or .csv sharh seed path",
    )
    parser.add_argument(
        "--output",
        default=str(repo_root / "app/src/main/assets/sharh_seed.json"),
        help="Output sharh_seed.json path",
    )
    parser.add_argument(
        "--manifest",
        default=str(repo_root / "app/src/main/assets/sources_manifest.json"),
        help="Path to sources_manifest.json",
    )
    parser.add_argument(
        "--kulliyat",
        default=str(repo_root / "app/src/main/assets/kulliyat_iqbal.dat"),
        help="Path to kulliyat_iqbal.dat",
    )
    args = parser.parse_args()

    valid_sources = load_manifest_ids(Path(args.manifest))
    poems = load_kulliyat_poems(Path(args.kulliyat))

    in_path = Path(args.input)
    if not in_path.exists():
        print(f"ERROR: Input file does not exist: {in_path}", file=sys.stderr)
        sys.exit(1)

    if in_path.suffix.lower() == ".csv":
        seed = csv_to_seed(in_path)
    else:
        seed = json.loads(in_path.read_text(encoding="utf-8"))

    errors = validate_seed(seed, valid_sources, poems)
    if errors:
        print("VALIDATION FAILED:", file=sys.stderr)
        for err in errors:
            print(f"  * {err}", file=sys.stderr)
        sys.exit(1)

    out_path = Path(args.output)
    out_path.parent.mkdir(parents=True, exist_ok=True)
    out_path.write_text(json.dumps(seed, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print_coverage_report(seed, poems)


if __name__ == "__main__":
    main()
