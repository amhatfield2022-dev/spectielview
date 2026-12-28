#!/usr/bin/env python3
"""Generate R.java for every library AAR from the aapt2 link output symbols.

aapt2 link only generates R.java for the app package. Library bytecode
references its own package's R fields, so we regenerate each library's R
class using the FINAL resource ids from the link's --output-text-symbols.

Usage: gen_lib_r.py <symbols.txt> <aarx_dir> <out_dir>
"""
import os
import re
import sys


def parse_rtxt(path):
    """Return {(type, name): ('int', value) | ('int[]', [values])}."""
    out = {}
    if not os.path.exists(path):
        return out
    buf = ""
    for raw in open(path):
        line = raw.strip()
        if buf:
            buf += " " + line
            if "}" in line:
                emit(buf, out)
                buf = ""
            continue
        if line.startswith("int[]") and "}" not in line:
            buf = line
            continue
        emit(line, out)
    return out


def emit(line, out):
    m = re.match(r"int\[\]\s+(\S+)\s+(\S+)\s*\{(.*)\}", line)
    if m:
        vals = [v.strip() for v in m.group(3).split(",") if v.strip()]
        out[(m.group(1), m.group(2))] = ("int[]", vals)
        return
    m = re.match(r"int\s+(\S+)\s+(\S+)\s+(\S+)$", line)
    if m:
        out[(m.group(1), m.group(2))] = ("int", m.group(3))


def main():
    symbols_path, aarx_dir, out_dir = sys.argv[1], sys.argv[2], sys.argv[3]
    final = parse_rtxt(symbols_path)
    generated = []
    for name in sorted(os.listdir(aarx_dir)):
        d = os.path.join(aarx_dir, name)
        rtxt = os.path.join(d, "R.txt")
        manifest = os.path.join(d, "AndroidManifest.xml")
        if not os.path.exists(rtxt) or not os.path.exists(manifest):
            continue
        mtxt = open(manifest, encoding="utf-8", errors="ignore").read()
        m = re.search(r'package="([^"]+)"', mtxt)
        if not m:
            continue
        pkg = m.group(1)
        if pkg == "com.spectrix.spectielview":
            continue
        lib_symbols = parse_rtxt(rtxt)
        if not lib_symbols:
            continue
        by_type = {}
        missing = 0
        for (typ, sym), (kind, _old) in sorted(lib_symbols.items()):
            if (typ, sym) not in final:
                missing += 1
                continue
            fkind, fval = final[(typ, sym)]
            by_type.setdefault(typ, []).append((sym, fkind, fval))
        if not by_type:
            continue
        lines = [f"package {pkg};", "public final class R {"]
        for typ, entries in by_type.items():
            lines.append(f"  public static final class {typ} {{")
            for sym, kind, val in entries:
                if kind == "int[]":
                    body = ", ".join(val)
                    lines.append(f"    public static final int[] {sym} = {{ {body} }};")
                else:
                    lines.append(f"    public static final int {sym} = {val};")
            lines.append("  }")
        lines.append("}")
        pkg_dir = os.path.join(out_dir, *pkg.split("."))
        os.makedirs(pkg_dir, exist_ok=True)
        with open(os.path.join(pkg_dir, "R.java"), "w") as f:
            f.write("\n".join(lines) + "\n")
        generated.append(f"{pkg} ({sum(len(v) for v in by_type.values())} symbols, {missing} missing)")
    print("generated R for:")
    for g in generated:
        print("  " + g)


if __name__ == "__main__":
    main()
