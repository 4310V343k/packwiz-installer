# packwiz-installer
An installer for launching packwiz modpacks with MultiMC. You'll need [the bootstrapper](https://github.com/comp500/packwiz-installer-bootstrap/releases) to actually use this.

## Overrides ZIP

A pack can advertise a ZIP of the files listed in its index.

```toml
[overrides-bundle]
url = "https://example.com/releases/0123456789ab/overrides.zip"
sha256 = "<64 hexadecimal characters>"
```

Use a release-specific URL and name ZIP entries relative to the pack root, as
resolved from the index. Include `.pw.toml` metadata and regular indexed files.
Publish the index and its files at their usual URLs for older installers and
updates. Publish the ZIP outside the index.

On a client install with no local manifest, the installer verifies the ZIP
against its SHA-256 and checks each entry against the index before using it.
It falls back to the individual URL if the archive or entry is unusable.
Mod JARs still follow the download instructions in their metadata.

Build with JDK 8 and use the resulting JAR to install a pack served over HTTP.

```sh
./gradlew build
mkdir -p /tmp/packwiz-client
java -cp build/dist/packwiz-installer.jar link.infra.packwiz.installer.Main \
  -g -s client --pack-folder /tmp/packwiz-client http://127.0.0.1:8000/pack.toml
```

The installer logs elapsed milliseconds for fetching and verifying the ZIP,
reading indexed metadata, resolving CurseForge downloads, and downloading
files and JARs when those phases run.
