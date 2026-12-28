#!/usr/bin/env python3
"""Minimal Maven dependency resolver that fetches everything with curl.

Why: this sandbox's egress proxy breaks Java's HTTP clients (Gradle daemon
sockets are blocked outright; Maven's HttpClient gets invalid responses on
CONNECT), while curl works reliably. This resolves the compile/runtime graph
for the SpectielView manual build the same way Jarvis's build-apk.sh works:
aapt2 + kotlinc + d8, no Gradle.

Implements the Maven model subset our dependency set uses: parent POMs,
properties, dependencyManagement (incl. import-scope BOMs), exclusions,
nearest-wins conflict resolution, compile/runtime scopes only.
"""
import os
import re
import subprocess
import sys
import xml.etree.ElementTree as ET
from collections import deque

NS = {"m": "http://maven.apache.org/POM/4.0.0"}
REPOS = [
    "https://dl.google.com/dl/android/maven2",
    "https://repo.maven.apache.org/maven2",
    "https://jitpack.io",
]
HERE = os.path.dirname(os.path.abspath(__file__))
CACHE = os.path.join(HERE, "pomcache")
DEPS = os.path.join(HERE, "deps")
os.makedirs(CACHE, exist_ok=True)
os.makedirs(DEPS, exist_ok=True)


def gav_path(g, a, v, filename):
    return f"{g.replace('.', '/')}/{a}/{v}/{filename}"


def fetch(url_path, dest):
    if os.path.exists(dest) and os.path.getsize(dest) > 0:
        return True
    for repo in REPOS:
        url = f"{repo}/{url_path}"
        r = subprocess.run(
            ["curl", "-sfL", "--retry", "3", "--max-time", "120", "-o", dest, url],
            capture_output=True,
        )
        if r.returncode == 0 and os.path.exists(dest) and os.path.getsize(dest) > 0:
            return True
    if os.path.exists(dest):
        os.remove(dest)
    return False


def fetch_pom(g, a, v):
    dest = os.path.join(CACHE, f"{g}-{a}-{v}.pom")
    if fetch(gav_path(g, a, v, f"{a}-{v}.pom"), dest):
        return dest
    return None


def text(el, tag):
    c = el.find(f"m:{tag}", NS)
    return c.text.strip() if c is not None and c.text else None


def subst(s, props, depth=0):
    if s is None or depth > 10:
        return s
    out = s
    while "${" in out:
        i = out.index("${")
        j = out.index("}", i)
        key = out[i + 2 : j]
        if key not in props:
            break
        out = out[:i] + props[key] + out[j + 1 :]
    return out


class Pom:
    def __init__(self, g, a, v):
        self.g, self.a, self.v = g, a, v
        self.props = {}
        self.dep_mgmt = {}  # (g,a) -> dict(version, scope, type, exclusions)
        self.deps = []  # list of dicts
        self._load()

    def _load(self):
        path = fetch_pom(self.g, self.a, self.v)
        if path is None:
            raise RuntimeError(f"POM not found: {self.g}:{self.a}:{self.v}")
        root = ET.parse(path).getroot()

        parent = root.find("m:parent", NS)
        parent_pom = None
        if parent is not None:
            pg, pa, pv = text(parent, "groupId"), text(parent, "artifactId"), text(parent, "version")
            parent_pom = Pom(pg, pa, pv)
            self.props.update(parent_pom.props)
            self.dep_mgmt.update(parent_pom.dep_mgmt)
            self.deps.extend(parent_pom.deps)

        self.props["project.groupId"] = self.g
        self.props["project.artifactId"] = self.a
        self.props["project.version"] = self.v
        self.props["pom.groupId"] = self.g
        self.props["pom.version"] = self.v
        props_el = root.find("m:properties", NS)
        if props_el is not None:
            for child in props_el:
                tag = child.tag.split("}")[-1]
                self.props[tag] = (child.text or "").strip()
        # resolve self-referential props
        for k in list(self.props):
            self.props[k] = subst(self.props[k], self.props)

        dm = root.find("m:dependencyManagement/m:dependencies", NS)
        if dm is not None:
            for d in dm.findall("m:dependency", NS):
                entry = self._parse_dep(d)
                if entry is None:
                    continue
                if entry.get("scope") == "import" and entry.get("type") == "pom":
                    bom = Pom(entry["g"], entry["a"], entry["v"])
                    for k, val in bom.dep_mgmt.items():
                        self.dep_mgmt.setdefault(k, val)
                else:
                    self.dep_mgmt[(entry["g"], entry["a"])] = entry

        deps_el = root.find("m:dependencies", NS)
        if deps_el is not None:
            own = []
            for d in deps_el.findall("m:dependency", NS):
                entry = self._parse_dep(d)
                if entry is not None:
                    own.append(entry)
            # child deps override parent's same-(g,a) entries
            keys = {(e["g"], e["a"]) for e in own}
            self.deps = [e for e in self.deps if (e["g"], e["a"]) not in keys] + own

    def _parse_dep(self, d):
        g = subst(text(d, "groupId"), self.props)
        a = subst(text(d, "artifactId"), self.props)
        if not g or not a:
            return None
        v = subst(text(d, "version"), self.props)
        scope = text(d, "scope") or "compile"
        typ = text(d, "type") or "jar"
        optional = (text(d, "optional") or "false") == "true"
        classifier = text(d, "classifier")
        excl = set()
        ex_el = d.find("m:exclusions", NS)
        if ex_el is not None:
            for e in ex_el.findall("m:exclusion", NS):
                excl.add((text(e, "groupId"), text(e, "artifactId")))
        mgmt = self.dep_mgmt.get((g, a))
        if mgmt:
            if not v:
                v = mgmt.get("v")
            if scope == "compile" and mgmt.get("scope"):
                scope = mgmt["scope"]
            if typ == "jar" and mgmt.get("type"):
                typ = mgmt["type"]
            excl |= mgmt.get("excl", set())
        return {"g": g, "a": a, "v": v, "scope": scope, "type": typ,
                "optional": optional, "classifier": classifier, "excl": excl}


def resolve_range(g, a, v):
    """Resolve a Maven version range like [1.9.3] or [1.0,2.0) via metadata."""
    if not any(c in v for c in "[("):
        return v
    inner = v.strip("[]()")
    parts = [p.strip() for p in inner.split(",")]
    if len(parts) == 1 and parts[0]:
        return parts[0]
    lo = parts[0] if parts else ""
    hi = parts[1] if len(parts) > 1 else ""
    dest = os.path.join(CACHE, f"{g}-{a}-metadata.xml")
    if not fetch(f"{g.replace('.', '/')}/{a}/maven-metadata.xml", dest):
        return lo or v
    root = ET.parse(dest).getroot()
    versions = [e.text.strip() for e in root.iter("version") if e.text]

    def key(ver):
        out = []
        for tok in ver.replace("-", ".").split("."):
            out.append((0, int(tok)) if tok.isdigit() else (1, tok))
        return out

    cands = [ver for ver in versions
             if (not lo or key(ver) >= key(lo)) and (not hi or key(ver) < key(hi))]
    return max(cands, key=key) if cands else (lo or v)


def version_key(ver):
    """Rough Maven version ordering: numeric tokens beat qualifiers;
    alpha < beta < rc < release."""
    qual_rank = {"alpha": 0, "a": 0, "beta": 1, "b": 1, "milestone": 2,
                 "m": 2, "rc": 3, "cr": 3, "snapshot": 4, "": 5, "release": 5,
                 "ga": 5, "final": 5, "sp": 6}
    out = []
    for tok in re.split(r"[.\-]", ver):
        if tok.isdigit():
            out.append((1, int(tok), ""))
        else:
            m = re.match(r"([a-zA-Z]+)(\d*)", tok)
            name, num = (m.group(1).lower(), m.group(2)) if m else (tok.lower(), "")
            out.append((0, qual_rank.get(name, 5), name))
            if num:
                out.append((1, int(num), ""))
    return out


def resolve(roots):
    """Gradle-style resolution: expand the union graph over all candidate
    versions, then pick the HIGHEST version per (group, artifact)."""
    candidates = {}
    processed = set()
    queue = deque(roots)
    while queue:
        dep = queue.popleft()
        if dep["scope"] in ("test", "provided", "import", "system"):
            continue
        if dep.get("optional"):
            continue
        if not dep["v"]:
            continue
        g, a = dep["g"], dep["a"]
        v = resolve_range(g, a, dep["v"])
        candidates.setdefault((g, a), set()).add(v)
        if (g, a, v) in processed:
            continue
        processed.add((g, a, v))
        try:
            pom = Pom(g, a, v)
        except RuntimeError as e:
            print(f"WARN: {e}", file=sys.stderr)
            continue
        for child in pom.deps:
            mgmt = pom.dep_mgmt.get((child["g"], child["a"]))
            if mgmt and not child["v"]:
                child = dict(child, v=mgmt.get("v"))
            queue.append(child)
    chosen = {}
    for (g, a), versions in candidates.items():
        best = max(versions, key=version_key)
        chosen[(g, a)] = {"g": g, "a": a, "v": best, "scope": "compile",
                          "type": "jar", "optional": False,
                          "classifier": None, "excl": set()}
    return chosen


def collapse_variants(chosen):
    """Gradle module metadata redirects multiplatform base artifacts to their
    platform variant (foo -> foo-android / foo-jvm); the POM graph contains
    both, with identical classes. Drop the base when a variant is present."""
    drop = set()
    for (g, a) in list(chosen):
        for suffix in ("-android", "-jvm"):
            if a.endswith(suffix):
                base = a[: -len(suffix)]
                if (g, base) in chosen:
                    drop.add((g, base))
    for key in drop:
        print(f"  collapse: dropping base artifact {key[0]}:{key[1]} (variant wins)")
        del chosen[key]
    return chosen


def main():
    import json

    roots_file = os.path.join(HERE, "roots.json")
    with open(roots_file) as f:
        roots = json.load(f)
    chosen = collapse_variants(resolve(roots))
    print(f"resolved {len(chosen)} artifacts")
    failed = []
    for (g, a), dep in sorted(chosen.items()):
        v, typ = dep["v"], dep["type"]
        if typ == "pom":
            continue
        # The artifact's own POM <packaging> is authoritative for the file type
        # (several Android libraries are declared as jar in dependents' POMs
        # but published as AARs).
        pom_path = fetch_pom(g, a, v)
        if pom_path:
            pkg = text(ET.parse(pom_path).getroot(), "packaging")
            if pkg in ("aar", "jar"):
                typ = pkg
        ext = "aar" if typ == "aar" else "jar"
        name = f"{a}-{v}"
        if dep.get("classifier"):
            name += f"-{dep['classifier']}"
        fname = f"{name}.{ext}"
        dest = os.path.join(DEPS, fname)
        if fetch(gav_path(g, a, v, fname), dest):
            print(f"  ok {g}:{a}:{v} ({ext})")
        else:
            failed.append(f"{g}:{a}:{v}:{ext}")
            print(f"  FAILED {g}:{a}:{v} ({ext})")
    if failed:
        print("FAILED downloads:", failed, file=sys.stderr)
        sys.exit(1)
    # Write the authoritative file list and remove stale downloads from
    # earlier runs (different versions / wrong packaging) so the deps dir
    # always matches the resolution exactly.
    wanted = set()
    for (g, a), dep in chosen.items():
        if dep["type"] == "pom":
            continue
        pom_path = fetch_pom(g, a, dep["v"])
        typ = dep["type"]
        if pom_path:
            pkg = text(ET.parse(pom_path).getroot(), "packaging")
            if pkg in ("aar", "jar"):
                typ = pkg
        ext = "aar" if typ == "aar" else "jar"
        name = f"{a}-{dep['v']}"
        if dep.get("classifier"):
            name += f"-{dep['classifier']}"
        wanted.add(f"{name}.{ext}")
    keep_extra = {"kotlin-compiler-embeddable-2.0.20.jar", "trove4j-1.0.20200330.jar"}
    with open(os.path.join(HERE, "deps-list.txt"), "w") as f:
        for name in sorted(wanted):
            f.write(name + "\n")
    for existing in os.listdir(DEPS):
        if existing not in wanted and existing not in keep_extra:
            os.remove(os.path.join(DEPS, existing))
            print(f"  pruned stale: {existing}")
    print(f"deps-list.txt: {len(wanted)} files")


if __name__ == "__main__":
    main()
