#!/usr/bin/env python3
"""Turn a Gradle user home's module cache into flatpak-builder sources.

Run the build once online against a fresh GRADLE_USER_HOME (see ../README.md);
the cache then holds exactly what the build resolved. Every cached file becomes
a `type: file` source laid out as a Maven repository under `offline-repository/`,
which the offline Flathub build reads through flathub-offline.init.gradle.

URLs are found by probing the repositories settings.gradle.kts declares, in
their order, with a HEAD request; a file no repository serves is an error,
never a silent omission.
"""

import argparse
import concurrent.futures
import hashlib
import json
import sys
import urllib.error
import urllib.request
from pathlib import Path

# The repositories settings.gradle.kts declares: pluginManagement first
# (gradlePluginPortal, mavenCentral, google), then dependencyResolutionManagement
# (mavenCentral, google, mchv for TDLight). Probed in order per artifact.
REPOSITORIES = [
    "https://plugins.gradle.org/m2/",
    "https://repo.maven.apache.org/maven2/",
    "https://dl.google.com/dl/android/maven2/",
    "https://mvn.mchv.eu/repository/mchv/",
]


def sha256_of(path: Path) -> str:
    digest = hashlib.sha256()
    with path.open("rb") as handle:
        for block in iter(lambda: handle.read(1 << 20), b""):
            digest.update(block)
    return digest.hexdigest()


def head_ok(url: str) -> bool:
    request = urllib.request.Request(url, method="HEAD")
    try:
        with urllib.request.urlopen(request, timeout=30) as response:
            return response.status == 200
    except (urllib.error.URLError, urllib.error.HTTPError, OSError):
        return False


def probe(group: str, artifact: str, version: str, filename: str) -> str | None:
    relative = "/".join(group.split(".") + [artifact, version])
    candidates = [filename]
    # Kotlin Multiplatform metadata can name a variant file without the
    # version while the repository stores it under the standard
    # artifact-version name; Gradle caches the file under the metadata name
    # but downloads it from the standard one.
    stem, _, ext = filename.rpartition(".")
    standard = f"{artifact}-{version}.{ext}"
    if stem and standard not in candidates:
        candidates.append(standard)
    for base in REPOSITORIES:
        for name in candidates:
            url = base + relative + "/" + name
            # Some repositories intermittently fail HEAD requests; retry once.
            if head_ok(url) or head_ok(url):
                return url
    return None


def collect(gradle_home: Path) -> dict:
    cache = gradle_home / "caches" / "modules-2" / "files-2.1"
    if not cache.is_dir():
        sys.exit(f"error: no Gradle module cache at {cache}")
    # (group, artifact, version, filename) -> local path
    found: dict[tuple[str, str, str, str], Path] = {}
    for path in sorted(cache.rglob("*")):
        if not path.is_file():
            continue
        parts = path.relative_to(cache).parts
        if len(parts) != 5:
            continue
        key = (parts[0], parts[1], parts[2], parts[4])
        previous = found.get(key)
        if previous is not None and sha256_of(previous) != sha256_of(path):
            sys.exit(
                f"error: {key[0]}:{key[1]}:{key[2]}/{key[3]} is in the cache "
                f"twice with different content ({previous} and {path})"
            )
        found[key] = path
    return found


def resolve(item: tuple[str, str, str, str], path: Path) -> dict:
    group, artifact, version, filename = item
    url = probe(group, artifact, version, filename)
    if url is None:
        return {"missing": f"{group}:{artifact}:{version}/{filename}"}
    group_dir = "/".join(group.split("."))
    return {
        "type": "file",
        "url": url,
        "sha256": sha256_of(path),
        "dest": f"offline-repository/{group_dir}/{artifact}/{version}",
        # Keep the name of the URL that serves the file: KMP metadata names
        # variant files without the version, and the offline build requests
        # them by the same metadata URL Gradle downloaded from.
        "dest-filename": url.rsplit("/", 1)[-1],
    }


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("gradle_home", nargs="+", type=Path, help="GRADLE_USER_HOME of the capture build")
    parser.add_argument("output", type=Path, help="flatpak sources JSON to write")
    args = parser.parse_args()

    found: dict[tuple[str, str, str, str], Path] = {}
    for home in args.gradle_home:
        found.update(collect(home))
    print(f"{len(found)} cached Maven files", file=sys.stderr)

    with concurrent.futures.ThreadPoolExecutor(max_workers=8) as pool:
        results = list(pool.map(lambda entry: resolve(*entry), sorted(found.items())))

    missing = sorted(result["missing"] for result in results if "missing" in result)
    if missing:
        print(f"{len(missing)} files no repository serves:", file=sys.stderr)
        for item in missing:
            print("  " + item, file=sys.stderr)
        sys.exit(1)

    unique: dict[tuple[str, str], dict] = {}
    for result in results:
        key = (result["dest"], result["dest-filename"])
        if key in unique and unique[key]["sha256"] != result["sha256"]:
            sys.exit(f"error: {key[1]} in {key[0]} resolves to two different files")
        unique[key] = result

    ordered = sorted(unique.values(), key=lambda result: (result["dest"], result["dest-filename"]))
    with args.output.open("w", encoding="utf-8") as handle:
        json.dump(ordered, handle, indent=2)
        handle.write("\n")
    print(f"wrote {len(ordered)} sources to {args.output}", file=sys.stderr)


if __name__ == "__main__":
    main()
