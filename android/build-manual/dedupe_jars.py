#!/usr/bin/env python3
"""Remove duplicate .class entries across the ordered d8 input jars.

Old AndroidX ktx jars (e.g. collection-ktx 1.2.0) bundle their core
library's classes; Gradle avoids the clash through module metadata, which
this manual pipeline does not consume. First jar wins (inputs are ordered:
app classes, AAR classes, then plain jars alphabetically); any jar that
loses classes is rewritten without them into the output directory.

Usage: dedupe_jars.py <out_dir> <jar1> [jar2 ...]  -> prints final jar paths
"""
import os
import sys
import zipfile

out_dir = sys.argv[1]
os.makedirs(out_dir, exist_ok=True)
seen = {}
result = []
for path in sys.argv[2:]:
    with zipfile.ZipFile(path) as z:
        names = z.namelist()
    classes = [n for n in names if n.endswith(".class")]
    dupes = [n for n in classes if n in seen]
    if not dupes:
        for n in classes:
            seen[n] = path
        result.append(path)
        continue
    kept = [n for n in names if n not in set(dupes)]
    for n in classes:
        if n not in dupes:
            seen[n] = path
    dest = os.path.join(out_dir, os.path.basename(path))
    with zipfile.ZipFile(path) as zin, zipfile.ZipFile(dest, "w", zipfile.ZIP_DEFLATED) as zout:
        for n in kept:
            zout.writestr(n, zin.read(n))
    print(f"deduped {os.path.basename(path)}: dropped {len(dupes)} duplicate classes", file=sys.stderr)
    result.append(dest)
for p in result:
    print(p)
