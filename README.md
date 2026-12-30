# PackOrderLab · Fabric

**[Download PackOrderLab-1.0.0+mc1.21.1.jar](https://github.com/PlutoClient/PackOrderLab/raw/refs/heads/main/downloads/PackOrderLab-1.0.0+mc1.21.1.jar)** · [Report a bug](https://github.com/PlutoClient/PackOrderLab/issues) · [Original browser edition](BROWSER.md)

Client-side mod for **Minecraft Java Edition 1.21.1**, Java 21. Install [Fabric Loader](https://fabricmc.net/use/installer/) 0.16.14 or newer, then place this JAR and [Fabric API 0.116.5 for 1.21.1](https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-api/0.116.5+1.21.1/fabric-api-0.116.5+1.21.1.jar) in your instance's `mods` directory. Launch the Fabric profile. No installation on the server is needed.

In a world, type **`/packorderlab`** in chat or assign **Open PackOrderLab** in Options → Controls → Key Binds → Miscellaneous. The shortcut starts unbound. The slash command is registered on the client. Use the wheel or arrow buttons to scroll. **Folder** opens the local `packorderlab/` directory under the instance root, where exports are written with unique filenames.

![PackOrderLab screen in Minecraft Java 1.21.1](preview.png)

## Using the mod

Find texture and model conflicts in ZIP resource packs. Changes are simulated locally and leave game settings intact.

1. Click **Active** to load the enabled local ZIP packs, highest priority first. Or drop one or more ZIP files on the screen. The ZIP root needs a `pack.mcmeta`.
2. Click a pack row and use **Up**, **Down** or **Remove**. Type a path fragment or status and press Enter to filter. Hover a long row for details or click a conflict to copy the priority chain.
3. **CSV** exports all collisions, including filtered-out paths.

Reads ZIP directory metadata without extraction. Matching size and CRC suggest similar content. Selected JSON types are flagged for merge review. Only base assets in ZIPs are indexed. Directory packs, overlays, filters, built-ins, server packs and mod-specific merging can affect actual results. Limits are 12 ZIPs of up to 128 MiB each, 45,000 entries per ZIP and 100,000 combined assets.

## Verification and development

SHA-256 of the prebuilt mod:

```text
ca7d602c384b25c8d785a309276ae74be65dd869aeb5a2315a29bd785569788c
```

The published JAR was compiled with Java 21 and remapped from Yarn names to Fabric intermediary with Tiny Remapper. The repository also includes a Loom build for development. With JDK 21 and Gradle 8.12, run `gradle build` for the remapped JAR under `build/libs` and `gradle runClient` for a development client. Use the regular JAR, not the sources archive.

Run the Java checks independently from the repository root with a JDK:
```sh
javac -encoding UTF-8 -d build/checks src/main/java/dev/plutoclient/packorderlab/Core.java src/test/java/dev/plutoclient/packorderlab/Checks.java
java -ea -cp build/checks dev.plutoclient.packorderlab.Checks
```

This independent community mod is MIT licensed. It is not affiliated with Mojang or Microsoft. Keep private world data and third-party assets out of bug reports.
