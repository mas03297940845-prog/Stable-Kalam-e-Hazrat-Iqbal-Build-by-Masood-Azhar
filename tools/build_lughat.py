#!/usr/bin/env python3
"""
Builds a compact multi-dictionary Urdu/Persian lexicon asset (urdu_lughat_v2.dat)
from one or more supplied TSV/CSV/JSON dictionary exports.

Rules:
- Fails loudly if any source_id is missing or not present in sources_manifest.json.
- Normalizes headwords with identical rules to Kotlin's UrduTextNormalizer.
- Merges duplicate normalized headwords while keeping each dictionary's record
  separate and labelled (e.g., فیروز اللغات / اظہر اللغات / بنیادی فرہنگ).
"""

import argparse
import csv
import json
import re
import sys
from collections import defaultdict
from pathlib import Path

DIACRITICS_RE = re.compile(r"[\u064B-\u065F\u0670\u06D6-\u06ED\u0640]")
PUNCT_STRIP_RE = re.compile(r"[،۔؟!؛:\u00AB\u00BB\"'()\[\]\-…*.,;:!?]")
MULTISPACE_RE = re.compile(r"\s+")


def normalize_urdu(text: str) -> str:
    if not text:
        return ""
    s = text.strip()
    s = s.replace("\u200D", "").replace("\u200C", " ")
    s = DIACRITICS_RE.sub("", s)
    s = PUNCT_STRIP_RE.sub("", s)
    replacements = {
        "ي": "ی",
        "ى": "ی",
        "ے": "ی",
        "ۓ": "ی",
        "ئ": "ی",
        "ك": "ک",
        "ڪ": "ک",
        "أ": "ا",
        "إ": "ا",
        "آ": "ا",
        "ٱ": "ا",
        "ة": "ہ",
        "ه": "ہ",
        "ھ": "ہ",
        "ۀ": "ہ",
        "ؤ": "و",
    }
    for src, dst in replacements.items():
        s = s.replace(src, dst)
    return MULTISPACE_RE.sub(" ", s).strip()


def load_manifest_ids(manifest_path: Path) -> dict[str, dict]:
    if not manifest_path.exists():
        print(f"ERROR: Manifest not found: {manifest_path}", file=sys.stderr)
        sys.exit(1)
    data = json.loads(manifest_path.read_text(encoding="utf-8"))
    out = {}
    for d in data.get("datasets", []):
        if isinstance(d, dict) and d.get("id"):
            out[d["id"]] = d
    return out


def parse_tsv_builtin(path: Path, source_id: str, dict_label: str) -> list[dict]:
    records = []
    with path.open("r", encoding="utf-8") as f:
        for line_no, raw in enumerate(f, start=1):
            line = raw.rstrip("\r\n")
            if not line.strip():
                continue
            parts = line.split("\t")
            if len(parts) < 7:
                print(f"ERROR: Malformed TSV row at {path}:{line_no}", file=sys.stderr)
                sys.exit(1)
            headword = parts[1].strip()
            origin = parts[2].strip()
            meanings = []
            for block in (parts[4], parts[5]):
                for piece in re.split(r"[،؛;]", block):
                    clean = piece.strip().strip("۔.: ")
                    if clean and clean not in meanings:
                        meanings.append(clean)
            nuance = parts[6].strip()
            norm_key = normalize_urdu(headword or parts[0])
            if not norm_key or not meanings:
                continue
            lang = "PERSIAN" if "فارسی" in origin else "URDU"
            records.append({
                "key": norm_key,
                "headword": headword,
                "sourceId": source_id,
                "dictLabel": dict_label,
                "origin": origin,
                "language": lang,
                "meanings": meanings[:6],
                "example": "",
                "nuance": nuance,
            })
    return records


def parse_csv_or_json(path: Path, default_source_id: str, default_label: str) -> list[dict]:
    records = []
    if path.suffix.lower() == ".json":
        rows = json.loads(path.read_text(encoding="utf-8"))
        if not isinstance(rows, list):
            print(f"ERROR: JSON dictionary must be a list of objects: {path}", file=sys.stderr)
            sys.exit(1)
    else:
        with path.open("r", encoding="utf-8-sig", newline="") as f:
            rows = list(csv.DictReader(f))

    for idx, row in enumerate(rows, start=1):
        src_id = (row.get("sourceId") or row.get("source_id") or default_source_id or "").strip()
        if not src_id:
            print(f"ERROR: Row {idx} in {path} is missing sourceId.", file=sys.stderr)
            sys.exit(1)
        headword = (row.get("headword") or row.get("word") or "").strip()
        if not headword:
            print(f"ERROR: Row {idx} in {path} is missing headword.", file=sys.stderr)
            sys.exit(1)
        meanings_raw = row.get("meanings") or row.get("meaning") or ""
        if isinstance(meanings_raw, list):
            meanings = [str(m).strip() for m in meanings_raw if str(m).strip()]
        else:
            meanings = [m.strip() for m in re.split(r"[|؛;]", str(meanings_raw)) if m.strip()]
        if not meanings:
            print(f"ERROR: Row {idx} ('{headword}') in {path} has empty meanings.", file=sys.stderr)
            sys.exit(1)

        records.append({
            "key": normalize_urdu(headword),
            "headword": headword,
            "sourceId": src_id,
            "dictLabel": (row.get("dictLabel") or row.get("dictionary") or default_label).strip(),
            "origin": (row.get("origin") or "اردو").strip(),
            "language": (row.get("language") or "URDU").strip(),
            "meanings": meanings[:8],
            "example": (row.get("example") or "").strip(),
            "nuance": (row.get("nuance") or "").strip(),
        })
    return records


def main() -> None:
    repo_root = Path(__file__).resolve().parent.parent
    parser = argparse.ArgumentParser(description="Build indexed multi-dictionary asset urdu_lughat_v2.dat.")
    parser.add_argument(
        "--source",
        action="append",
        default=[],
        help="Input spec as path|source_id|dict_label (can repeat for Firoz-ul-Lughat, Azhar-ul-Lughat, etc.)",
    )
    parser.add_argument(
        "--manifest",
        default=str(repo_root / "app/src/main/assets/sources_manifest.json"),
        help="Path to sources_manifest.json",
    )
    parser.add_argument(
        "--output",
        default=str(repo_root / "app/src/main/assets/urdu_lughat_v2.dat"),
        help="Output urdu_lughat_v2.dat path",
    )
    args = parser.parse_args()

    manifest = load_manifest_ids(Path(args.manifest))
    sources = args.source or [
        f"{repo_root / 'app/src/main/assets/urdu_lughat.dat'}|urdu_lughat_builtin|بنیادی فرہنگ"
    ]

    grouped: dict[str, list[dict]] = defaultdict(list)
    total_records = 0

    for spec in sources:
        parts = spec.split("|")
        if len(parts) != 3:
            print(f"ERROR: --source must be 'path|source_id|dict_label', got '{spec}'", file=sys.stderr)
            sys.exit(1)
        file_path = Path(parts[0])
        source_id = parts[1].strip()
        dict_label = parts[2].strip()
        if source_id not in manifest:
            print(f"ERROR: Unknown sourceId '{source_id}' not in manifest.", file=sys.stderr)
            sys.exit(1)
        if not file_path.exists():
            print(f"ERROR: Input dictionary file not found: {file_path}", file=sys.stderr)
            sys.exit(1)

        if file_path.suffix.lower() in {".csv", ".json"}:
            recs = parse_csv_or_json(file_path, source_id, dict_label)
        else:
            recs = parse_tsv_builtin(file_path, source_id, dict_label)

        for r in recs:
            if r["sourceId"] not in manifest:
                print(f"ERROR: Record '{r['headword']}' references unknown sourceId '{r['sourceId']}'.", file=sys.stderr)
                sys.exit(1)
            grouped[r["key"]].append(r)
            total_records += 1

    out_path = Path(args.output)
    out_path.parent.mkdir(parents=True, exist_ok=True)
    # Compact UTF-8 line-oriented format: line 1 = metadata header, subsequent lines = key\tjson_entries
    with out_path.open("w", encoding="utf-8") as out:
        header = {
            "version": 2,
            "headwords": len(grouped),
            "records": total_records,
        }
        out.write("#KALAM_LUGHAT_V2\t" + json.dumps(header, ensure_ascii=False) + "\n")
        for key in sorted(grouped.keys()):
            payload = [
                {
                    "w": r["headword"],
                    "s": r["sourceId"],
                    "d": r["dictLabel"],
                    "o": r["origin"],
                    "l": r["language"],
                    "m": r["meanings"],
                    "e": r["example"],
                    "n": r["nuance"],
                }
                for r in grouped[key]
            ]
            out.write(f"{key}\t{json.dumps(payload, ensure_ascii=False, separators=(',', ':'))}\n")

    print(f"Generated {out_path} with {len(grouped)} unique normalized headwords ({total_records} dictionary records).")


if __name__ == "__main__":
    main()
