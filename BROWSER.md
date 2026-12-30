# PackOrderLab

Inspect Minecraft Java resource pack ZIPs offline. Reorder packs, trace asset collisions and export a report without extracting textures.

**[Download the ZIP](https://github.com/PlutoClient/PackOrderLab/archive/refs/heads/main.zip)** · [Report a problem](https://github.com/PlutoClient/PackOrderLab/issues)

Extract the entire folder, then open **index.html** in a current desktop Chrome, Edge or Firefox. Keep **engine.js** beside it. The demo loads automatically. No server, game installation, sign-in or network connection is required. This is a companion tool, so it stays outside your mods folder.

## Resolve a texture conflict

1. Add your Java pack ZIPs together. The first import replaces the synthetic demo. Further imports append below the current stack.
2. Use **Up** and **Down** to match the in-game order. Search for the affected resource, such as `textures/block/stone.png`.
3. Compare the first match and the full priority chain. Reverse the suspect packs and compare again. CSV includes all flagged paths across all pages, independent of filters.

**Different** means that size or CRC differs. **Likely same** is a metadata hint only. **Review merge** flags selected path families such as languages, sounds, fonts and blockstates that need closer inspection. **Ambiguous** flags duplicate paths inside the same archive.

The tool reads standard UTF-8 ZIP central directories and requires a root pack.mcmeta. It never extracts assets. No ZIP64, split or encrypted archives. It does not validate file contents, resource versions, filtering, [overlays](https://www.minecraft.net/en-us/article/minecraft-snapshot-23w31a), modded lookup or actual game load order. Limits are 12 packs, 128 MiB and 45,000 ZIP entries per pack, 100,000 combined assets.

## Development

The calculations live in `engine.js`. The page contains the interface and local export logic. Run the tests with Node.js 22 or newer from the extracted folder.

```sh
node --test test.cjs
```

When reporting a bug, include your browser, the steps and a small synthetic example. Keep private world data and third-party assets out of issues. Pull requests with a regression test are welcome.

MIT licensed. Independent project, unaffiliated with Mojang or Microsoft.
