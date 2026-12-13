# VoidWave update manifest

The app checks `https://abhinavzmp.bond/voidwave/update.json` on launch and from
**Settings → About → Check for Updates**. Host this file yourself; no GitHub API
or token is involved.

A ready-to-edit copy lives at [voidwave-update.json.example](voidwave-update.json.example).

```json
{
  "version": "5.5.5",
  "title": "VoidWave 5.5.5",
  "published_at": "2026-12-13T16:30:00Z",
  "page_url": "https://abhinavzmp.bond/#projects",
  "notes": "Adds the in-app Admin screen (Settings → About → Admin): unlock with the admin name to see site visitors and send or clear the site notification. Keeps the restored Liquid Glass blur, the playback auto-advance fix and the one-time rating prompt.",
  "assets": [
    {
      "name": "VoidWave-v5.5.5-universal.apk",
      "url": "https://abhinavzmp.bond/voidwave/VoidWave-v5.5.5-universal.apk",
      "size": 43764646,
      "sha256": "1eb2dbdb20c912a8e0e535df5f39d154b0b8a59b1b7fe7e3b16c39c318fed2f9"
    }
  ]
}
```

- `version` is required and is compared with the installed version name.
- `page_url` is opened by the dialog's **Release page** button and when no APK
  is listed.
- `notes` is shown in the dialog as Markdown.
- Each asset needs a `.apk` name, an absolute `url` (relative paths are resolved
  against the manifest), a byte `size`, and a lowercase or uppercase `sha256`.
  An asset without `sha256` still opens in the browser instead of installing
  in-app.
- Asset names are matched to the installed build: `vivo` for the OriginOS
  package, `android7`/`legacy` for the minSdk 24 build, `uncompressed`/`raw`
  for the raw release, and `universal` for everything else. Include one APK per
  variant you ship.
