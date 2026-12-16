#!/usr/bin/env python3
"""Build offline Bible assets for LaBible from the validated Mission 02 sources.

Read-only on the source archives. Output is written to app/src/main/assets/bible.
"""
from __future__ import annotations

import hashlib
import json
import os
import re
import sys
import unicodedata
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SOURCE_ROOT = Path(r"C:\Users\HP\Documents\LaBible_Mission02_Sources")
LSG_ZIP = SOURCE_ROOT / "LS1910" / "fraLSG_usfm.zip"
GLAire_EPUB = SOURCE_ROOT / "Glaire" / "glaire_1905_wikisource.epub"
OUT_DIR = ROOT / "app" / "src" / "main" / "assets" / "bible"

LSG_ID = "FRA_LSG_1910"
GLA_ID = "FRA_GLAIRE_1905"
SKIP_MARKERS = {
    "h", "toc", "toc1", "toc2", "mt", "mt1", "imt", "ip", "is", "iot", "io", "ie",
    "cl", "cp", "d", "ca", "ms", "mr", "sd", "sp", "r",
}

# Canonical 73-book order. Codes follow USFM where available.
CANON = [
    ("GEN", "Genèse", "OT", False), ("EXO", "Exode", "OT", False),
    ("LEV", "Lévitique", "OT", False), ("NUM", "Nombres", "OT", False),
    ("DEU", "Deutéronome", "OT", False), ("JOS", "Josué", "OT", False),
    ("JDG", "Juges", "OT", False), ("RUT", "Ruth", "OT", False),
    ("1SA", "1 Samuel", "OT", False), ("2SA", "2 Samuel", "OT", False),
    ("1KI", "1 Rois", "OT", False), ("2KI", "2 Rois", "OT", False),
    ("1CH", "1 Chroniques", "OT", False), ("2CH", "2 Chroniques", "OT", False),
    ("EZR", "Esdras", "OT", False), ("NEH", "Néhémie", "OT", False),
    ("TOB", "Tobie", "OT", True), ("JDT", "Judith", "OT", True),
    ("EST", "Esther", "OT", False), ("JOB", "Job", "OT", False),
    ("PSA", "Psaumes", "OT", False), ("PRO", "Proverbes", "OT", False),
    ("ECC", "Ecclésiaste", "OT", False), ("SNG", "Cantique des cantiques", "OT", False),
    ("WIS", "Sagesse", "OT", True), ("SIR", "Ecclésiastique", "OT", True),
    ("ISA", "Ésaïe", "OT", False), ("JER", "Jérémie", "OT", False),
    ("LAM", "Lamentations", "OT", False), ("BAR", "Baruch", "OT", True),
    ("EZK", "Ézéchiel", "OT", False), ("DAN", "Daniel", "OT", False),
    ("HOS", "Osée", "OT", False), ("JOL", "Joël", "OT", False),
    ("AMO", "Amos", "OT", False), ("OBA", "Abdias", "OT", False),
    ("JON", "Jonas", "OT", False), ("MIC", "Michée", "OT", False),
    ("NAM", "Nahum", "OT", False), ("HAB", "Habacuc", "OT", False),
    ("ZEP", "Sophonie", "OT", False), ("HAG", "Aggée", "OT", False),
    ("ZEC", "Zacharie", "OT", False), ("MAL", "Malachie", "OT", False),
    ("1MA", "1 Machabées", "OT", True), ("2MA", "2 Machabées", "OT", True),
    ("MAT", "Matthieu", "NT", False), ("MRK", "Marc", "NT", False),
    ("LUK", "Luc", "NT", False), ("JHN", "Jean", "NT", False),
    ("ACT", "Actes", "NT", False), ("ROM", "Romains", "NT", False),
    ("1CO", "1 Corinthiens", "NT", False), ("2CO", "2 Corinthiens", "NT", False),
    ("GAL", "Galates", "NT", False), ("EPH", "Éphésiens", "NT", False),
    ("PHP", "Philippiens", "NT", False), ("COL", "Colossiens", "NT", False),
    ("1TH", "1 Thessaloniciens", "NT", False), ("2TH", "2 Thessaloniciens", "NT", False),
    ("1TI", "1 Timothée", "NT", False), ("2TI", "2 Timothée", "NT", False),
    ("TIT", "Tite", "NT", False), ("PHM", "Philémon", "NT", False),
    ("HEB", "Hébreux", "NT", False), ("JAS", "Jacques", "NT", False),
    ("1PE", "1 Pierre", "NT", False), ("2PE", "2 Pierre", "NT", False),
    ("1JN", "1 Jean", "NT", False), ("2JN", "2 Jean", "NT", False),
    ("3JN", "3 Jean", "NT", False), ("JUD", "Jude", "NT", False),
    ("REV", "Apocalypse", "NT", False),
]

GLA_BOOK_FILES = {
    "TOB": "Tobie.xhtml", "JDT": "Judith.xhtml", "WIS": "Sagesse.xhtml",
    "SIR": "Ecclesiastique.xhtml", "BAR": "Baruch.xhtml",
    "1MA": "I_Machabees.xhtml", "2MA": "II_Machabees.xhtml",
    "EST": "Esther.xhtml", "DAN": "Daniel.xhtml",
}
GLA_CHAPTER_FILTER = {
    "EST": {11, 12, 13, 14, 15, 16}, "DAN": {13, 14},
}
SUPPLEMENTS = [
    ("EST_ADD_11", "EST", 11, "Supplément d'Esther 11"),
    ("EST_ADD_12", "EST", 12, "Supplément d'Esther 12"),
    ("EST_ADD_13", "EST", 13, "Supplément d'Esther 13"),
    ("EST_ADD_14", "EST", 14, "Supplément d'Esther 14"),
    ("EST_ADD_15", "EST", 15, "Supplément d'Esther 15"),
    ("EST_ADD_16", "EST", 16, "Supplément d'Esther 16"),
    ("DAN_SUSANNE", "DAN", 13, "Susanne"),
    ("DAN_BEL_ET_DRAGON", "DAN", 14, "Bel et le Dragon"),
]


def sha256(path: Path) -> str:
    h = hashlib.sha256()
    with path.open("rb") as f:
        for chunk in iter(lambda: f.read(1024 * 1024), b""):
            h.update(chunk)
    return h.hexdigest()


def esc(value: str) -> str:
    return (value.replace("\\", "\\\\").replace("\t", "\\t").replace("\r", " ").replace("\n", "\\n"))


def fold(value: str) -> str:
    value = unicodedata.normalize("NFD", value.lower())
    value = "".join(c for c in value if unicodedata.category(c) != "Mn")
    return value.replace("œ", "oe").replace("æ", "ae")


def clean(text: str) -> str:
    # Remove footnote and cross-reference blocks entirely.
    text = re.sub(r"\\[fx]\s+.*?\\[fx]\*", " ", text, flags=re.S)
    # Keep the displayed word of \w ...|attributes\w* constructs.
    text = re.sub(r"\\[+]?w\s+([^|\\]+)\|[^\\]*\\[+]?w\*", r"\1", text)
    # Remove remaining USFM markers and their inline attributes.
    text = re.sub(r"\\[+]?[a-zA-Z0-9]+\*", " ", text)
    text = re.sub(r"\\[+]?[a-zA-Z0-9]+(?:\[[^\]]*\])?(?:\|[^\\]*)?", " ", text)
    text = text.replace("|", " ")
    text = re.sub(r"\s+", " ", text)
    return text.strip()


def parse_usfm(zf: zipfile.ZipFile) -> dict:
    books = {}
    for name in zf.namelist():
        if not name.endswith(".usfm"):
            continue
        text = zf.read(name).decode("utf-8-sig", errors="replace")
        code, french = "", ""
        chapters = []
        current_chapter = None
        current_verse = None
        buffer = []
        for line in text.splitlines():
            s = line.lstrip()
            bs = "\\"
            if s.startswith(bs + "id ") and not code:
                code = s[3:].strip().split()[0]
            elif s.startswith(bs + "h ") and not french:
                french = s[2:].strip()
            elif s.startswith(bs + "c "):
                if current_chapter is not None and current_verse is not None:
                    chapters[-1]["verses"].append({"number": current_verse, "text": clean(" ".join(buffer))})
                current_chapter = int(s[2:].strip())
                current_verse = None
                buffer = []
                chapters.append({"number": current_chapter, "verses": []})
            elif s.startswith(bs + "v ") and current_chapter is not None:
                if current_verse is not None:
                    chapters[-1]["verses"].append({"number": current_verse, "text": clean(" ".join(buffer))})
                parts = s[2:].strip().split(maxsplit=1)
                current_verse = int(parts[0])
                buffer = [parts[1] if len(parts) > 1 else ""]
            elif current_verse is not None:
                marker_match = re.match(r"\\([a-zA-Z0-9]+)", s)
                marker = marker_match.group(1) if marker_match else ""
                if marker in SKIP_MARKERS or marker.startswith(("f", "x", "r", "s")):
                    continue
                buffer.append(line)
        if current_chapter is not None and current_verse is not None:
            chapters[-1]["verses"].append({"number": current_verse, "text": clean(" ".join(buffer))})
        if code:
            books[code] = {"code": code, "name": french, "chapters": chapters}
    return books


def epub_book_names() -> dict:
    return {code: name for code, name, _, _ in CANON}


def parse_epub(zf: zipfile.ZipFile, wanted: set) -> dict:
    q = '"'
    names = zf.namelist()
    result = {}
    for code in wanted:
        suffix = GLA_BOOK_FILES[code]
        matches = [n for n in names if n.startswith("OPS/c") and n.endswith(".xhtml") and n.endswith(suffix)]
        if not matches:
            raise RuntimeError(f"Missing Glaire XHTML for {code}")
        path = sorted(matches)[0]
        text = zf.read(path).decode("utf-8", errors="replace")
        heads = []
        for m in re.finditer(r'id="' + r'CHAPITRE_(\d+)[^"]*"|id="' + r'CHAPITRE_PREMIER[^"]*"', text):
            num = int(m.group(1)) if m.group(1) else 1
            heads.append((m.start(), num))
        starts = {}
        for pos, num in heads:
            starts[num] = pos  # last occurrence is the full heading
        ordered = sorted(starts.items(), key=lambda kv: kv[1])
        chapters = []
        for idx, (num, start) in enumerate(ordered):
            allowed = GLA_CHAPTER_FILTER.get(code)
            if allowed is not None and num not in allowed:
                continue
            end = ordered[idx + 1][1] if idx + 1 < len(ordered) else len(text)
            seg = text[start:end]
            seg = re.sub(r"<sup\b[^>]*>.*?</sup>", " ", seg, flags=re.S)
            verses = []
            for pm in re.finditer(r"<p\b[^>]*>(.*?)</p>", seg, flags=re.S):
                plain = re.sub(r"<[^>]+>", " ", pm.group(1))
                plain = re.sub(r"\[\d+\]", " ", plain)
                plain = re.sub(r"\(\d+\.?\)", " ", plain)
                plain = re.sub(r"\s+", " ", plain).strip()
                marks = list(re.finditer(r"(?:^|\s)(\d+)\.", plain))
                for i, mark in enumerate(marks):
                    vnum = int(mark.group(1))
                    vstart = mark.end()
                    vend = marks[i + 1].start() if i + 1 < len(marks) else len(plain)
                    vtext = plain[vstart:vend].strip()
                    if vtext:
                        verses.append({"number": vnum, "text": vtext})
            chapters.append({"number": num, "verses": verses})
        chapters.sort(key=lambda c: c["number"])
        result[code] = {"code": code, "name": epub_book_names()[code], "chapters": chapters}
    return result


def main() -> None:
    if not LSG_ZIP.exists() or not GLAire_EPUB.exists():
        raise SystemExit("Source archives not found")
    OUT_DIR.mkdir(parents=True, exist_ok=True)
    with zipfile.ZipFile(LSG_ZIP) as z:
        lsg = parse_usfm(z)
    with zipfile.ZipFile(GLAire_EPUB) as z:
        gla = parse_epub(z, {c for c, _, _, d in CANON if d} | {"EST", "DAN"})

    translation_rows = [
        ["translation", LSG_ID, "Louis Segond 1910", "fr",
         "Domaine public (déclaré par eBible.org)", "https://ebible.org/Scriptures/details.php?id=fraLSG", sha256(LSG_ZIP)],
        ["translation", GLA_ID, "Jean-Baptiste Glaire 1905", "fr",
         "Transcription Wikisource CC BY-SA 4.0 (déclarée); œuvre domaine public",
         "https://fr.wikisource.org/wiki/Jean-Baptiste_Glaire/La_Sainte_Bible_selon_la_Vulgate", sha256(GLAire_EPUB)],
    ]

    book_rows, chapter_rows, verse_rows = [], [], []
    chapter_id = 0
    verse_id = 0
    supplement_by_book_chapter = {(b, c): sid for sid, b, c, _ in SUPPLEMENTS}
    counts = {"books": {}, "chapters": {}, "verses": {}}

    for order, (code, name, testament, deutero) in enumerate(CANON, start=1):
        trans = GLA_ID if deutero else LSG_ID
        source = gla.get(code) if deutero else lsg.get(code)
        if source is None:
            raise RuntimeError(f"Missing parsed book {code}")
        book_rows.append(["book", order, code, name, source["name"], testament, trans,
                          "1" if deutero else "0",
                          "1" if code in {"EST", "DAN"} else "0"])
        total_verses = 0
        for ch in source["chapters"]:
            supplement_id = supplement_by_book_chapter.get((code, ch["number"]), "")
            chapter_id += 1
            chapter_rows.append(["chapter", chapter_id, code, ch["number"], trans,
                                 "1" if supplement_id else "0", supplement_id,
                                 len(ch["verses"]), f"{name} {ch['number']}"])
            for v in ch["verses"]:
                verse_id += 1
                ref = f"{name} {ch['number']}:{v['number']}"
                text = clean(v["text"])
                verse_rows.append(["verse", verse_id, chapter_id, code, ch["number"],
                                   v["number"], "", text, ref, trans, supplement_id, ""])
                total_verses += 1
        counts["books"][code] = {"name": name, "chapters": len(source["chapters"]), "verses": total_verses}

    # Glaire supplements for Esther and Daniel are stored as separate chapters
    # attached to the same canonical books, never replacing the LS1910 text.
    supplement_rows = [["supplement", sid, book, chapter, label] for sid, book, chapter, label in SUPPLEMENTS]
    for sid, book, chapter, label in SUPPLEMENTS:
        src = next((c for c in gla[book]["chapters"] if c["number"] == chapter), None)
        if src is None or not src["verses"]:
            raise RuntimeError(f"Missing Glaire supplement {sid}")
        chapter_id += 1
        chapter_rows.append(["chapter", chapter_id, book, chapter, GLA_ID, "1", sid,
                             len(src["verses"]), f"{epub_book_names()[book]} {chapter}"])
        for v in src["verses"]:
            verse_id += 1
            ref = f"{epub_book_names()[book]} {chapter}:{v['number']}"
            text = clean(v["text"])
            verse_rows.append(["verse", verse_id, chapter_id, book, chapter,
                               v["number"], "", text, ref, GLA_ID, sid, ""])
        counts["books"][book]["verses"] += len(src["verses"])
        counts["books"][book]["chapters"] += 1

    meta_rows = [["meta", "canon_books", str(len(CANON))],
                 ["meta", "ot_books", str(sum(1 for _, _, t, _ in CANON if t == "OT"))],
                 ["meta", "nt_books", str(sum(1 for _, _, t, _ in CANON if t == "NT"))],
                 ["meta", "deuterocanonical_books", str(sum(1 for _, _, _, d in CANON if d))],
                 ["meta", "chapters", str(chapter_id)], ["meta", "verses", str(verse_id)],
                 ["meta", "note", "Glaire Psalm/Psalter anomalies documented in Mission03 do not affect imported books; original references preserved."]]

    rows = meta_rows + translation_rows + supplement_rows + book_rows + chapter_rows + verse_rows
    with (OUT_DIR / "bible.tsv").open("w", encoding="utf-8", newline="\n") as f:
        for row in rows:
            f.write("\t".join(esc(str(v)) for v in row) + "\n")

    (OUT_DIR / "counts.json").write_text(json.dumps({
        "books": len(CANON), "chapters": chapter_id, "verses": verse_id,
        "lsg_verses": sum(1 for r in verse_rows if r[9] == LSG_ID),
        "glaire_verses": sum(1 for r in verse_rows if r[9] == GLA_ID),
        "per_book": counts["books"],
    }, ensure_ascii=False, indent=2), encoding="utf-8")
    print(json.dumps({"books": len(CANON), "chapters": chapter_id, "verses": verse_id,
                      "file": str(OUT_DIR / "bible.tsv")}, ensure_ascii=False))


if __name__ == "__main__":
    main()
