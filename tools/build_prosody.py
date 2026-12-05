#!/usr/bin/env python3
"""
Extracts candidate Qafia & Radif entries from ghazals in app/src/main/assets/kulliyat_iqbal.dat
and writes app/src/main/assets/prosody.json.

Only explicitly verified ghazals whose trailing radif & qafia match the exact corpus tokens
receive reviewStatus = "reviewed"; heuristic candidates receive reviewStatus = "needs_review"
and are excluded from playable Qafia & Radif Hunter questions until scholar review.
"""

import argparse
import json
import re
from pathlib import Path

PUNCT_RE = re.compile(r"[!؟،۔؛:\"'()\[\]\-…*.,;?!|/«»]+")

# Curated verified ghazal radifs verified directly against kulliyat_iqbal.dat tokens.
VERIFIED_GHAZAL_RADIFS = {
    "urdu_002_001": {
        "radif": "میں",
        "meterNote": "",
        "meterReviewStatus": "needs_review",
    },
    "urdu_002_002": {
        "radif": "تیرا ہے یا میرا",
        "meterNote": "",
        "meterReviewStatus": "needs_review",
    },
    "urdu_002_003": {
        "radif": "کر",
        "meterNote": "",
        "meterReviewStatus": "needs_review",
    },
    "urdu_002_004": {
        "radif": "",
        "meterNote": "",
        "meterReviewStatus": "needs_review",
    },
    "urdu_002_006": {
        "radif": "نہ بن جائے",
        "meterNote": "",
        "meterReviewStatus": "needs_review",
    },
    "urdu_002_007": {
        "radif": "ہے ساقی",
        "meterNote": "",
        "meterReviewStatus": "needs_review",
    },
    "urdu_002_008": {
        "radif": "اے ساقی",
        "meterNote": "",
        "meterReviewStatus": "needs_review",
    },
    "urdu_002_014": {
        "radif": "سمجھا تھا میں",
        "meterNote": "",
        "meterReviewStatus": "needs_review",
    },
}


def clean_tokens(line: str) -> list[str]:
    stripped = PUNCT_RE.sub(" ", line).strip()
    return [t for t in stripped.split() if t]


def longest_common_radif(lines: list[list[str]]) -> list[str]:
    if len(lines) < 3:
        return []
    first = lines[0]
    best: list[str] = []
    for k in range(1, min(5, len(first))):
        suffix = first[-k:]
        matches = sum(1 for tok in lines if len(tok) > k and tok[-k:] == suffix)
        if matches >= max(3, int(len(lines) * 0.7)):
            best = suffix
    return best


def parse_kulliyat_ghazals(kulliyat_path: Path) -> list[dict]:
    ghazals = []
    current = None
    with kulliyat_path.open("r", encoding="utf-8") as f:
        for raw_line in f:
            line = raw_line.rstrip("\n")
            if line.startswith("P\t"):
                if current and len(current["verses"]) >= 3 and "غزل" in current["categoryLabel"]:
                    ghazals.append(current)
                cols = line.split("\t")
                current = {
                    "poemId": cols[1] if len(cols) > 1 else "",
                    "language": cols[2] if len(cols) > 2 else "URDU",
                    "titleUrdu": cols[4] if len(cols) > 4 else "",
                    "bookUrdu": cols[6] if len(cols) > 6 else "",
                    "categoryLabel": cols[9] if len(cols) > 9 else "",
                    "verses": [],
                }
            elif line.startswith("V\t") and current is not None:
                cols = line.split("\t")
                if len(cols) >= 4:
                    lines = [s.strip() for s in cols[3].split("|||") if s.strip()]
                    if lines:
                        current["verses"].append(
                            {
                                "verseIndex": int(cols[2]) if cols[2].isdigit() else len(current["verses"]) + 1,
                                "lines": lines,
                            }
                        )
    if current and len(current["verses"]) >= 3 and "غزل" in current["categoryLabel"]:
        ghazals.append(current)
    return ghazals


def build_prosody_records(ghazals: list[dict]) -> list[dict]:
    records = []
    for g in ghazals:
        pid = g["poemId"]
        second_misras = [clean_tokens(v["lines"][-1]) for v in g["verses"] if v["lines"]]
        curated = VERIFIED_GHAZAL_RADIFS.get(pid)

        if curated:
            radif_str = curated["radif"]
            radif_tokens = radif_str.split()
            review_status = "reviewed"
        else:
            radif_tokens = longest_common_radif(second_misras)
            radif_str = " ".join(radif_tokens)
            review_status = "needs_review"

        qafias = []
        couplet_samples = []
        for v in g["verses"]:
            tokens = clean_tokens(v["lines"][-1])
            if radif_tokens and len(tokens) > len(radif_tokens) and tokens[-len(radif_tokens):] == radif_tokens:
                qafia = tokens[-(len(radif_tokens) + 1)]
            elif not radif_tokens and tokens:
                qafia = tokens[-1]
            else:
                qafia = ""
            if qafia:
                if qafia not in qafias:
                    qafias.append(qafia)
                couplet_samples.append(
                    {
                        "coupletIndex": v["verseIndex"],
                        "coupletText": " / ".join(v["lines"]),
                        "qafia": qafia,
                        "radif": radif_str,
                    }
                )

        if not qafias:
            continue

        records.append(
            {
                "poemId": pid,
                "language": g["language"],
                "titleUrdu": g["titleUrdu"],
                "bookUrdu": g["bookUrdu"],
                "radif": radif_str,
                "qafias": qafias,
                "coupletSamples": couplet_samples,
                "behrNote": curated["meterNote"] if curated else "",
                "behrReviewStatus": curated["meterReviewStatus"] if curated else "needs_review",
                "reviewStatus": review_status,
                "sourceId": "kulliyat_iqbal",
            }
        )
    return records


def main() -> None:
    repo_root = Path(__file__).resolve().parent.parent
    parser = argparse.ArgumentParser(description="Build prosody.json from kulliyat_iqbal.dat.")
    parser.add_argument(
        "--kulliyat",
        default=str(repo_root / "app/src/main/assets/kulliyat_iqbal.dat"),
    )
    parser.add_argument(
        "--output",
        default=str(repo_root / "app/src/main/assets/prosody.json"),
    )
    args = parser.parse_args()

    ghazals = parse_kulliyat_ghazals(Path(args.kulliyat))
    records = build_prosody_records(ghazals)
    reviewed_count = sum(1 for r in records if r["reviewStatus"] == "reviewed")

    payload = {
        "schemaVersion": 1,
        "sourceId": "kulliyat_iqbal",
        "reviewedCount": reviewed_count,
        "totalEntries": len(records),
        "entries": records,
    }
    out = Path(args.output)
    out.parent.mkdir(parents=True, exist_ok=True)
    out.write_text(json.dumps(payload, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(f"Wrote {len(records)} prosody records ({reviewed_count} reviewed, {len(records) - reviewed_count} needs_review) to {out}")


if __name__ == "__main__":
    main()
