# Flatpak packaging for pixelGram

App ID: **`xyz.jettax.pixelgram`** (from `pixelgram.jettax.xyz`).

The Flathub manifest builds the pinned release **from source, offline**:
Flathub builders have no network inside `build-commands`, so Gradle runs with
`--offline` against a pinned, local copy of every Maven artifact it needs —
the same approach Flathub accepted for other Compose Desktop apps
(`com.prof18.feedflow`) and Gradle apps in general.

## Files

- `xyz.jettax.pixelgram.yml` — the Flathub manifest. Everything it needs is a
  pinned source: the release tag's GitHub archive, the Gradle distribution,
  `gradle-sources.json` (every Maven artifact the build resolves, generated),
  and the `path` sources below.
- `xyz.jettax.pixelgram.desktop` — XDG desktop entry.
- `xyz.jettax.pixelgram.metainfo.xml` — AppStream metainfo (keep the release
  list in sync when tagging).
- `flathub-offline.init.gradle` — Gradle init script that replaces every
  repository `settings.gradle.kts` declares with the local offline repository.
- `tools/gradle-cache-to-sources.py` — generates `gradle-sources.json` from a
  Gradle module cache (CI runs it for you, see below).
- `gradle-sources.json` — generated, committed. Everything the offline build
  downloads, laid out as a Maven repository under `offline-repository/`.
- `patches/` — small backports the pinned release needs to compile (Flathub
  style). The capture job applies every patch in the directory before building;
  the manifest lists each one as a `type: patch` source. Drop a patch once the
  manifest moves to a release that contains it upstream.

Icons are installed from the release tag itself (`packaging/icons/hicolor/`),
so no icon files live here.

## CI

`.github/workflows/build.yml` has two jobs:

- `flatpak-deps` — downloads the archive the manifest pins, runs
  `:createDistributable` online against a fresh Gradle user home, turns the
  resulting module cache into `gradle-sources.json`, uploads it as an artifact
  and commits it to the branch when it changed.
- `flatpak` — installs the generated `gradle-sources.json` next to the
  manifest, builds with `flatpak-builder` (in the
  `ghcr.io/flathub-infra/flatpak-github-actions:freedesktop-26.08` container)
  with `--mirror-screenshots-url=https://dl.flathub.org/media/` like Flathub's
  own builder, then runs `flatpak-builder-lint` on the manifest and the built
  repository, and uploads the `.flatpak` bundle.

Both run on pull requests touching `packaging/flatpak/**` or the workflow, on
pushes that trigger the workflow, and via `workflow_dispatch`.

## Each release

1. Add the release to the metainfo's `<releases>` before tagging.
2. After the release, point the manifest's `archive` source at the new tag's
   URL and sha256 (`sha256sum` of the `archive/refs/tags/vX.Y.Z.tar.gz`
   download), and commit. CI regenerates `gradle-sources.json` for that tag
   and commits it.
3. Copy `xyz.jettax.pixelgram.yml`, `xyz.jettax.pixelgram.desktop`,
   `xyz.jettax.pixelgram.metainfo.xml`, `flathub-offline.init.gradle`,
   `gradle-sources.json` and any file under `patches/` from the branch into
   the Flathub app repository (once accepted, `flathub/xyz.jettax.pixelgram`),
   and open the update PR **by hand** — see the AI note below.

## Submitting to Flathub

Submission pull requests go from a fork of `flathub/flathub` against its
`new-pr` branch, and **must be made by a person**: Flathub's
`submission-checker` bot closes any PR whose description does not carry the
official checklist, and Flathub's [Generative AI policy] and the
`AGENTS.md` of `flathub/flathub` prohibit AI tools from opening or automating
submission PRs and from generating manifests (an AI-opened PR for this app
was closed within minutes). A submission PR that reuses the prepared files
still needs a human to fill the
[official template](https://github.com/flathub/flathub/blob/master/.github/pull_request_template.md):

1. **Application description** (brief, in the PR body).
2. **A video** showcasing the app on Linux inside the Flatpak — record it
   from the `pixelGram-x86_64.flatpak` bundle that the CI job uploads as an
   artifact on every run.
3. Checklist confirmations: the [application ID rules][appid], the
   [submission requirements][reqs] and [guide][reqs2] (including the
   development-history requirement), the AI disclosure for the AI-assisted
   parts of this packaging (manifest, tools, metadata — approximate extent:
   all files in `packaging/flatpak/` except `gradle-sources.json`, which the
   CI generates), and the attestation that the submission PR itself was not
   AI-generated or automated. Per the policy, Flathub does not accept
   AI-generated or AI-assisted content in manifests even with disclosure, so
   review and rework these files personally before submitting.
4. **Your role** in the project (author/developer/upstream contributor).

[appid]: https://docs.flathub.org/docs/for-app-authors/requirements#application-id
[reqs]: https://docs.flathub.org/docs/for-app-authors/requirements
[reqs2]: https://docs.flathub.org/docs/for-app-authors/submission
[Generative AI policy]: https://docs.flathub.org/docs/for-app-authors/requirements#generative-ai-policy

Also before / while submitting:

- **Domain verification.** `xyz.jettax.pixelgram` is verified by serving the
  token Flathub provides at
  `https://pixelgram.jettax.xyz/.well-known/org.flathub.VerifiedApps.txt`.
  This site is served from the `docs/` directory, so the token file goes to
  `docs/.well-known/org.flathub.VerifiedApps.txt`.
- **Architectures.** The manifest builds x86_64 only: TDLib, JavaFX, Skiko
  and JavaCV/FFmpeg natives are selected by host architecture in
  `build.gradle.kts`, and the JavaCV/FFmpeg natives ship for linux-x86_64
  only as of v0.55.7.

The fork `JettaXP/flathub` already holds the branch `xyz.jettax.pixelgram`
with the six submission files (identical to the ones CI validated), based on
the upstream `new-pr` branch.

## Building locally

```bash
flatpak remote-add --user --if-not-exists flathub https://dl.flathub.org/repo/flathub.flatpakrepo
# generate gradle-sources.json (or take the committed one)
python3 tools/gradle-cache-to-sources.py ~/.gradle gradle-sources.json
flatpak-builder --user --force-clean --repo=repo --default-branch=stable \
  --mirror-screenshots-url=https://dl.flathub.org/media/ \
  builddir xyz.jettax.pixelgram.yml
flatpak-builder-lint manifest xyz.jettax.pixelgram.yml
flatpak-builder-lint repo repo
flatpak build-bundle repo pixelGram.flatpak xyz.jettax.pixelgram stable \
  --runtime-repo=https://dl.flathub.org/repo/flathub.flatpakrepo
```

Note: the generator's probe list and the init script cover exactly the four
repositories `settings.gradle.kts` declares (Gradle Plugin Portal, Maven
Central, Google Maven, TDLight's mchv). New repositories in settings require
touching both.
