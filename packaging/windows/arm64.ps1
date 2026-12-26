$ErrorActionPreference = 'Stop'
$PSNativeCommandUseErrorActionPreference = $true
$version = $env:APP_VERSION
$root = 'arm\pixelGram'
New-Item -ItemType Directory -Force arm, arm-dist | Out-Null
Copy-Item 'build\compose\binaries\main\app\pixelGram' $root -Recurse
Rename-Item "$root\pixelGram.exe" 'pixelGram-runtime.exe'
Rename-Item "$root\app\pixelGram.cfg" 'pixelGram-runtime.cfg'
'ziglang==0.13.0 --hash=sha256:b64b2aa936ebbfeecfbb2611df331a5474edebe1246b98c2f56d6ae4d58b71fc' | Set-Content arm\compiler.txt -Encoding ascii
python -m pip install --require-hashes -r arm\compiler.txt
'1 ICON "packaging/icons/pixelgram.ico"' | Set-Content icon.rc -Encoding ascii
python -m ziglang cc -target aarch64-windows-gnu -O2 -municode -mwindows packaging/windows/arm64.c icon.rc -luser32 -o "$root\pixelGram.exe"
$bytes = [IO.File]::ReadAllBytes("$root\pixelGram.exe")
if ([BitConverter]::ToUInt16($bytes, [BitConverter]::ToInt32($bytes, 60) + 4) -ne 0xAA64) { throw 'Expected an ARM64 launcher' }
dotnet tool install wix --version 5.0.2 --tool-path arm\tools
.\arm\tools\wix.exe build -arch arm64 -d "Version=$version" -sval -o "arm-dist\pixelGram-$version-windows-arm64.msi" packaging\windows\arm64.wxs
Remove-Item arm-dist\*.wixpdb -ErrorAction SilentlyContinue
New-Item -ItemType Directory "$root\pixelgram-data" | Out-Null
7z a "arm-dist\pixelGram-$version-windows-portable-arm64.zip" $root
