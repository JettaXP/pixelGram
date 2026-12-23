set -euo pipefail
version=${1:?Missing release version}
id=com.pixelgram.desktop
archive="pixelGram-$version-linux-x86_64.tar.gz"
awk -v file="$archive" '$2 == file' SHA256SUMS-linux.txt | sha256sum -c -
flatpak build-init flatpak-build "$id" org.freedesktop.Sdk org.freedesktop.Platform 25.08
dest=flatpak-build/files
mkdir -p "$dest/opt" "$dest/bin"
tar -xzf "$archive" -C "$dest/opt" --exclude=pixelGram/pixelgram-data
test ! -d "$dest/opt/pixelGram/pixelgram-data"
test -x "$dest/opt/pixelGram/bin/pixelGram"
"$dest/opt/pixelGram/lib/runtime/bin/java" -version
ln -s ../opt/pixelGram/bin/pixelGram "$dest/bin/pixelgram"
install -Dm644 "packaging/arch/$id.desktop" "$dest/share/applications/$id.desktop"
install -Dm644 LICENSE "$dest/share/licenses/$id/LICENSE"
for size in 16 24 32 48 64 128 256 512; do
    install -Dm644 "packaging/icons/hicolor/$size.png" "$dest/share/icons/hicolor/${size}x${size}/apps/$id.png"
done
flatpak build-finish --command=pixelgram --share=network --share=ipc --socket=x11 --device=dri \
    --socket=pulseaudio --filesystem=xdg-download --talk-name=org.freedesktop.Notifications flatpak-build
flatpak build-export flatpak-repo flatpak-build stable
flatpak build-bundle --runtime-repo=https://flathub.org/repo/flathub.flatpakrepo flatpak-repo "pixelGram-$version-x86_64.flatpak" "$id" stable
