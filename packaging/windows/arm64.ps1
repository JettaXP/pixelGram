$ErrorActionPreference = 'Stop'
$PSNativeCommandUseErrorActionPreference = $true
$version = $env:APP_VERSION
$root = 'arm\pixelGram'
New-Item -ItemType Directory -Force arm, arm-dist | Out-Null
Copy-Item 'build\compose\binaries\main-release\app\pixelGram' $root -Recurse
Rename-Item "$root\pixelGram.exe" 'pixelGram-runtime.exe'
Rename-Item "$root\app\pixelGram.cfg" 'pixelGram-runtime.cfg'
'ziglang==0.13.0 --hash=sha256:b64b2aa936ebbfeecfbb2611df331a5474edebe1246b98c2f56d6ae4d58b71fc' | Set-Content arm\compiler.txt -Encoding ascii
python -m pip install --require-hashes -r arm\compiler.txt
'1 ICON "packaging/icons/pixelgram.ico"' | Set-Content icon.rc -Encoding ascii
python -m ziglang cc -target aarch64-windows-gnu -O2 -municode '-Wl,--subsystem,windows' packaging/windows/arm64.c icon.rc -luser32 -o "$root\pixelGram.exe"
$bytes = [IO.File]::ReadAllBytes("$root\pixelGram.exe")
if ([BitConverter]::ToUInt16($bytes, [BitConverter]::ToInt32($bytes, 60) + 4) -ne 0xAA64) { throw 'Expected an ARM64 launcher' }
dotnet tool install wix --version 5.0.2 --tool-path arm\tools
python packaging/windows/arm64.py
.\arm\tools\wix.exe build -arch arm64 -d "Version=$version" -o "arm-dist\pixelGram-$version-windows-arm64.msi" arm\client.wxs
$msi = Get-Item "arm-dist\pixelGram-$version-windows-arm64.msi"
if ($msi.Length -lt 50MB) { throw 'MSI payload missing' }
$installer = New-Object -ComObject WindowsInstaller.Installer
$db = $installer.OpenDatabase($msi.FullName, 0)
$view = $db.OpenView('SELECT `FileSize` FROM `File`')
$view.Execute()
$total = 0L
while ($record = $view.Fetch()) { $total += $record.IntegerData(1) }
$view.Close()
$expected = (Get-ChildItem -File -Recurse $root | Measure-Object -Property Length -Sum).Sum
if ($total -ne $expected) { throw "MSI payload size $total differs from $expected" }
Remove-Item arm-dist\*.wixpdb -ErrorAction SilentlyContinue
New-Item -ItemType Directory "$root\pixelgram-data" | Out-Null
Push-Location arm
try {
    7z a "..\arm-dist\pixelGram-$version-windows-portable-arm64.zip" pixelGram
} finally {
    Pop-Location
}
