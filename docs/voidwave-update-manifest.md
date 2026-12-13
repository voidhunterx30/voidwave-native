# VoidWave update manifest

The app checks `https://abhinavzmp.bond/voidwave/update.json` on launch and from
**Settings → About → Check for Updates**. Host this file yourself; no GitHub API
or token is involved.

A ready-to-edit copy lives at [voidwave-update.json.example](voidwave-update.json.example).

```json
{
  "version": "5.5.4",
  "title": "VoidWave 5.5.4",
  "published_at": "2026-12-13T10:30:00Z",
  "page_url": "https://abhinavzmp.bond/#projects",
  "notes": "Restores the Liquid Glass frost effect that 5.5.3 dropped on reduced-quality devices. Includes the 5.5.3 playback auto-advance fix and the one-time rating prompt.",
  "assets": [
    {
      "name": "VoidWave-v5.5.4-universal.apk",
      "url": "https://abhinavzmp.bond/voidwave/VoidWave-v5.5.4-universal.apk",
      "size": 43698280,
      "sha256": "e254d8ac4cc490bfaf5c96ee3dad0d07bb745fc803e00f3375caeb4fc2ced730"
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
