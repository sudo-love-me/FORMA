#!/usr/bin/env python3
"""Generate a lockfile-derived CycloneDX component BOM and license review report.

Uses only the Python standard library and cached Gradle metadata. No network access.
Missing license metadata is reported as unresolved; it is never inferred from coordinates.
"""
from __future__ import annotations
import argparse
import json
import os
import re
import uuid
import zipfile
from collections import defaultdict
from datetime import datetime, timezone
from pathlib import Path
from urllib.parse import quote
from xml.etree import ElementTree

LOCKFILES = ("app/gradle.lockfile", "prototype-android/gradle.lockfile", "buildscript-gradle.lockfile")


def local_name(tag: str) -> str:
    return tag.rsplit("}", 1)[-1]


def child_text(parent: ElementTree.Element, wanted: str) -> str:
    for child in list(parent):
        if local_name(child.tag) == wanted:
            return (child.text or "").strip()
    return ""


def parse_lockfile(path: Path, root: Path) -> list[dict]:
    records = []
    relative = path.relative_to(root).as_posix()
    for number, raw in enumerate(path.read_text(encoding="utf-8").splitlines(), 1):
        line = raw.strip()
        if not line or line.startswith("#"):
            continue
        coordinate, separator, config_text = line.partition("=")
        if not separator:
            raise ValueError(f"{relative}:{number}: missing '=' separator")
        if coordinate == "empty":
            continue
        parts = coordinate.split(":")
        if len(parts) != 3 or not all(parts):
            raise ValueError(f"{relative}:{number}: invalid module coordinate")
        records.append({
            "group": parts[0], "name": parts[1], "version": parts[2],
            "lockfile": relative,
            "configurations": sorted({x.strip() for x in config_text.split(",") if x.strip()}),
        })
    return records


def read_pom_licenses(path: Path) -> list[dict]:
    root = ElementTree.parse(path).getroot()
    node = next((x for x in list(root) if local_name(x.tag) == "licenses"), None)
    if node is None:
        return []
    found = set()
    for item in list(node):
        if local_name(item.tag) != "license":
            continue
        name, url, distribution = (
            child_text(item, "name"), child_text(item, "url"), child_text(item, "distribution")
        )
        if name or url:
            found.add((name or "Name not declared", url, distribution))
    return [
        {"name": n, "url": u, "distribution": d}
        for n, u, d in sorted(found)
    ]


def find_archive_license_files(module_dir: Path) -> list[str]:
    found = set()
    if not module_dir.exists():
        return []
    for archive_path in sorted(module_dir.rglob("*")):
        if not archive_path.is_file() or archive_path.suffix.lower() not in {".jar", ".aar"}:
            continue
        try:
            with zipfile.ZipFile(archive_path) as archive:
                for member in archive.namelist():
                    if Path(member).name.lower().startswith(("license", "licence", "notice", "copying")):
                        found.add(f"{archive_path.name}!/{member}")
        except (OSError, zipfile.BadZipFile):
            continue
    return sorted(found)


def component_scope(lockfiles: dict[str, set[str]]) -> str:
    configs = lockfiles.get("app/gradle.lockfile", set())
    if "releaseRuntimeClasspath" in configs:
        return "required"
    return "optional" if "app/gradle.lockfile" in lockfiles else "excluded"


def collect_components(root: Path, cache: Path) -> list[dict]:
    merged = {}
    for relative in LOCKFILES:
        path = root / relative
        if not path.is_file():
            raise FileNotFoundError(f"Required Gradle lockfile is missing: {relative}")
        for record in parse_lockfile(path, root):
            key = (record["group"], record["name"], record["version"])
            item = merged.setdefault(key, {"lockfiles": defaultdict(set)})
            item["lockfiles"][record["lockfile"]].update(record["configurations"])

    result = []
    for key in sorted(merged):
        group, name, version = key
        module_dir = cache / group / name / version
        pom_licenses = set()
        for pom in sorted(module_dir.rglob("*.pom")) if module_dir.exists() else []:
            try:
                for item in read_pom_licenses(pom):
                    pom_licenses.add((item["name"], item["url"], item["distribution"]))
            except (OSError, ElementTree.ParseError):
                continue
        archive_files = [] if pom_licenses else find_archive_license_files(module_dir)
        status = "declared-in-pom" if pom_licenses else (
            "artifact-license-file-needs-manual-review" if archive_files else "unresolved"
        )
        lockfiles = {p: sorted(c) for p, c in sorted(merged[key]["lockfiles"].items())}
        configs = sorted({x for values in lockfiles.values() for x in values})
        scope = component_scope(merged[key]["lockfiles"])
        purl = "pkg:maven/" + quote(group, safe=".-_") + "/" + quote(name, safe=".-_") + "@" + quote(version, safe=".-_")
        bom_component = {
            "type": "library", "bom-ref": purl, "name": name, "version": version,
            "purl": purl, "scope": scope,
            "properties": [
                {"name": "forma:lockfiles", "value": ", ".join(lockfiles)},
                {"name": "forma:configurations", "value": ", ".join(configs)},
                {"name": "forma:license-metadata-status", "value": status},
                {"name": "forma:artifact-license-files", "value": ", ".join(archive_files)},
            ],
        }
        if pom_licenses:
            bom_component["licenses"] = [
                {"license": {"name": n, **({"url": u} if u else {})}}
                for n, u, _d in sorted(pom_licenses)
            ]
        result.append({
            "coordinate": ":".join(key), "scope": scope, "lockfiles": lockfiles,
            "licenses": [{"name": n, "url": u, "distribution": d} for n, u, d in sorted(pom_licenses)],
            "artifact_license_files": archive_files, "license_status": status,
            "bom_component": bom_component,
        })
    return result


def app_version(root: Path) -> str:
    text = (root / "app/build.gradle.kts").read_text(encoding="utf-8")
    match = re.search(r'versionName\s*=\s*"([^"]+)"', text)
    return match.group(1) if match else "unknown"


def bundled_license_files(root: Path) -> list[str]:
    roots = (root / "app/src/main/assets", root / "third_party", root / "prototype-android/src/main/assets")
    found = set()
    for base in roots:
        if not base.exists():
            continue
        for path in base.rglob("*"):
            if not path.is_file():
                continue
            if path.name.lower().startswith(("license", "licence", "notice", "copying")) or "licenses" in {x.lower() for x in path.parts}:
                found.add(path.relative_to(root).as_posix())
    return sorted(found)


def build_bom(components: list[dict], version: str, commit: str) -> dict:
    serial = uuid.uuid5(uuid.NAMESPACE_URL, f"forma-gradle-inventory:{commit}")
    return {
        "bomFormat": "CycloneDX", "specVersion": "1.6",
        "serialNumber": f"urn:uuid:{serial}", "version": 1,
        "metadata": {
            "timestamp": datetime.now(timezone.utc).replace(microsecond=0).isoformat(),
            "component": {"type": "application", "name": "FORMA", "version": version},
            "tools": {"components": [{"type": "application", "name": "FORMA Gradle inventory generator", "version": "1.0.0"}]},
            "properties": [
                {"name": "forma:inventory-scope", "value": "Gradle lockfile components; dependency relationships are not represented"},
                {"name": "forma:license-source", "value": "Maven POM declarations and cached JAR/AAR license filenames"},
            ],
        },
        "components": [x["bom_component"] for x in components],
    }


def build_report(components: list[dict], assets: list[str], version: str, commit: str) -> str:
    declared = sum(x["license_status"] == "declared-in-pom" for x in components)
    artifact_only = sum(x["license_status"] == "artifact-license-file-needs-manual-review" for x in components)
    unresolved = sum(x["license_status"] == "unresolved" for x in components)
    lines = [
        "# FORMA Gradle Dependency and License Inventory", "",
        f"- App version: {version}", f"- Source commit: {commit}",
        f"- Locked components: {len(components)}", f"- POM-declared licenses: {declared}",
        f"- Artifact license files requiring review: {artifact_only}",
        f"- Unresolved license metadata: {unresolved}", "",
        "Generated from committed Gradle lockfiles and metadata already present in the local Gradle cache. No network requests are made and licenses are never inferred from group or artifact names.",
        "", "| Scope | Coordinate | License declaration | Status | Lockfile |",
        "|---|---|---|---|---|",
    ]
    for item in components:
        names = "; ".join(x["name"] for x in item["licenses"])
        if not names and item["artifact_license_files"]:
            names = "License file present; manual identification required"
        if not names:
            names = "Not found"
        lines.append("| " + " | ".join((
            item["scope"], item["coordinate"], names, item["license_status"], ", ".join(item["lockfiles"])
        )) + " |")
    lines.extend(["", "## Manual review required", ""])
    review = [x for x in components if x["license_status"] != "declared-in-pom"]
    for item in review:
        lines.append(f"- {item['coordinate']} — {item['license_status']}")
        for filename in item["artifact_license_files"]:
            lines.append(f"  - Cached artifact file: {filename}")
    if not review:
        lines.append("No missing POM license declarations were detected. Human review is still required before release.")
    lines.extend(["", "## Bundled asset license files", ""])
    for filename in assets:
        suffix = " (prototype-only; not packaged in the regular FORMA app)" if filename.startswith("prototype-android/") else ""
        lines.append(f"- {filename}{suffix}")
    lines.extend([
        "", "## Scope and limitations", "",
        "- required identifies regular-app releaseRuntimeClasspath components; optional identifies other app lockfile components; excluded identifies prototype/build-tool components not shipped in the regular FORMA APK.",
        "- The CycloneDX file inventories locked components but does not encode dependency relationships, Android SDK/NDK contents, external model downloads or bundled assets as components.",
        "- POM license declarations and archive license filenames are evidence for review, not a legal determination. Artifact-only and unresolved entries must be manually investigated before public release.",
        "- Bundled fonts/icons and prototype-only assets are listed above and in docs/THIRD_PARTY_NOTICES.md.", "",
    ])
    return "\n".join(lines)


def generate(root: Path, cache: Path, output: Path, commit: str) -> dict:
    components = collect_components(root, cache)
    if not components:
        raise RuntimeError("No locked Gradle components were found.")
    version = app_version(root)
    bom = build_bom(components, version, commit)
    report = build_report(components, bundled_license_files(root), version, commit)
    output.mkdir(parents=True, exist_ok=True)
    (output / "forma-gradle-components.cdx.json").write_text(json.dumps(bom, indent=2, sort_keys=True) + "\n", encoding="utf-8")
    (output / "forma-dependency-licenses.md").write_text(report, encoding="utf-8")
    return {
        "components": len(components),
        "declared": sum(x["license_status"] == "declared-in-pom" for x in components),
        "artifact_only": sum(x["license_status"] == "artifact-license-file-needs-manual-review" for x in components),
        "unresolved": sum(x["license_status"] == "unresolved" for x in components),
    }


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--root", type=Path, default=Path(__file__).resolve().parents[1])
    parser.add_argument("--gradle-cache", type=Path, required=True)
    parser.add_argument("--output-dir", type=Path, required=True)
    parser.add_argument("--commit-sha", default=os.environ.get("GITHUB_SHA", "unknown"))
    args = parser.parse_args()
    root, cache, output = args.root.resolve(), args.gradle_cache.resolve(), args.output_dir.resolve()
    if not root.is_dir():
        parser.error(f"Repository root does not exist: {root}")
    if not cache.is_dir():
        parser.error(f"Gradle module cache does not exist: {cache}")
    summary = generate(root, cache, output, args.commit_sha)
    print(f"Generated dependency inventory: {summary['components']} components, {summary['declared']} POM-declared licenses, {summary['artifact_only']} artifact-only, {summary['unresolved']} unresolved.")
    print(f"CycloneDX BOM: {output / 'forma-gradle-components.cdx.json'}")
    print(f"License report: {output / 'forma-dependency-licenses.md'}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
