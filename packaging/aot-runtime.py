import hashlib
import os
from pathlib import Path
import platform
import subprocess
import tempfile

checksums = {
    "linux-x64": "fa55f740a8d15d25bcb6953cc4bab75803f9ddc22436981232b074ef54277f1e9619635328a62595e467cbf1ee00b95d23f93cf49f6ffb1b00c68f99a16ac14a",
    "osx-aarch64": "3466265df5ebd5267a999d834ed2aa0fda88bc205101f755f1485b0a478198780f271909e2260d6ca1ebef3ccfd553b3312f3c7ab82ed409aea569921531c138",
    "windows-x64": "023de312f570107372fa0b829cc2e211f962a5f88aa098e73372a37608ba3eccd41305ba3360b540831f8a6c9ce973a5e57ead829f3c5da3c5489b62de545657",
}

system = {"Darwin": "osx", "Linux": "linux", "Windows": "windows"}[platform.system()]
arch = {"arm64": "aarch64", "aarch64": "aarch64", "x86_64": "x64", "amd64": "x64"}[platform.machine().lower()]
target = f"{system}-{arch}"
filename = f"jbrsdk-25.0.5.1-{target}-b635.117.tar.gz"
destination = Path(tempfile.mkdtemp(prefix="pixelgram-jbr-", dir=os.environ["RUNNER_TEMP"]))
archive = destination / filename
subprocess.run(["curl", "-fsSL", "--retry", "4", "-o", str(archive),
                f"https://cache-redirector.jetbrains.com/intellij-jbr/{filename}"], check=True)
digest = hashlib.sha512()
with archive.open("rb") as stream:
    for block in iter(lambda: stream.read(1024 * 1024), b""):
        digest.update(block)
if digest.hexdigest() != checksums[target]:
    raise RuntimeError("JetBrains Runtime checksum mismatch")
subprocess.run(["tar", "-xzf", filename, "--strip-components=1"], cwd=destination, check=True)
archive.unlink()
home = destination / "Contents/Home" if system == "osx" else destination
subprocess.run([str(home / "bin/java"), "-version"], check=True)
with open(os.environ["GITHUB_ENV"], "a", encoding="utf-8") as env:
    print(f"PIXELGRAM_AOT_JDK={home}", file=env)
