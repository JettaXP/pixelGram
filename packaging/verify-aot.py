import os
from pathlib import Path
import platform
import subprocess
import tempfile

root = Path("build/compose/binaries/main-release/app").resolve()
system = platform.system()
image = root / ("pixelGram.app" if system == "Darwin" else "pixelGram")
executable = {
    "Darwin": "Contents/MacOS/pixelGram",
    "Linux": "bin/pixelGram",
    "Windows": "pixelGram.exe",
}[system]
cache, = image.rglob("app.aot")
if not cache.stat().st_size:
    raise RuntimeError("Empty AOT cache")
print(f"AOT cache size: {cache.stat().st_size} bytes", flush=True)
with tempfile.TemporaryDirectory(prefix="AOT relocation ", dir=root.parent) as folder:
    moved = image.rename(Path(folder) / image.name)
    try:
        env = dict(os.environ, JAVA_TOOL_OPTIONS="-XX:AOTMode=on -Xlog:aot=info -Dcompose.aot.training-run=true")
        subprocess.run([str(moved / executable), "--test"], env=env, check=True, timeout=120)
    finally:
        moved.rename(image)
