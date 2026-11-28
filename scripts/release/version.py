#!/usr/bin/env python3
"""Validate SemVer releases and derive constrained native installer versions.

No third-party packages, no repository mutations. Build metadata lives in
build-info.properties and artifact provenance, not in installer versions.
"""
import argparse
import json
import re
from pathlib import Path

CORE = r"(0|[1-9][0-9]*)"
RELEASE_RE = re.compile(
    rf"^({CORE})[.]({CORE})[.]({CORE})(?:-(alpha|beta|rc)[.]({CORE}))?$"
)
ORDER = {"alpha": 0, "beta": 1, "rc": 2}


def parse(version):
    if not RELEASE_RE.fullmatch(version):
        raise ValueError(f"Invalid release SemVer: {version!r}; expected x.y.z[-alpha|beta|rc.N]")
    core = version.split("-")[0]
    major, minor, patch = (int(x) for x in core.split("."))
    if major > 255 or minor > 65535 or patch > 65535:
        raise ValueError("Version exceeds Windows MSI numeric limits (255.65535.65535)")
    if "-" not in version:
        return (major, minor, patch, 1, 0, 0)
    label, number = version.split("-", 1)[1].split(".")
    if int(number) < 1:
        raise ValueError("Prerelease sequence must start at 1")
    return (major, minor, patch, 0, ORDER[label], int(number))


def release_data(version, run_number, tags=()):
    candidate = parse(version)
    for existing in tags:
        name = existing.strip().removeprefix("v")
        try:
            earlier = parse(name)
        except ValueError:
            continue
        if earlier >= candidate:
            raise ValueError(f"Release {version} must be newer than existing tag v{name}")
    if not 1 <= run_number <= 65535:
        raise ValueError("Workflow run number must be 1..65535 for preview MSI versions")
    preview = "-" in version
    base = version.split("-")[0]
    return {
        "version": version,
        "tag": "v" + version,
        "prerelease": str(preview).lower(),
        "channel": "preview" if preview else "stable",
        "package_version": f"1.0.{run_number}" if preview else base,
        "app_name": "EnclosureFX Preview" if preview else "EnclosureFX",
    }


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--version", required=True)
    parser.add_argument("--run-number", type=int, required=True)
    parser.add_argument("--tags-file", type=Path)
    parser.add_argument("--github-output", type=Path)
    args = parser.parse_args()
    tags = args.tags_file.read_text().splitlines() if args.tags_file else []
    result = release_data(args.version, args.run_number, tags)
    if args.github_output:
        with args.github_output.open("a", encoding="utf-8") as file:
            for key, value in result.items():
                file.write(f"{key}={value}\n")
    print(json.dumps(result, indent=2, sort_keys=True))


if __name__ == "__main__":
    main()
