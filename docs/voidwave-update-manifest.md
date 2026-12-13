# VoidWave update manifest

The app checks `https://abhinavzmp.bond/voidwave/update.json` on launch and from
**Settings → About → Check for Updates**. Host this file yourself; no GitHub API
or token is involved.

A ready-to-edit copy lives at [voidwave-update.json.example](voidwave-update.json.example).

```json
{
  "version": "5.5.3",
  "title": "VoidWave 5.5.3",
  "published_at": "2026-12-13T09:00:00Z",
  "page_url": "https://abhinavzmp.bond/#projects",
  "notes": "Playback fix: when a song ends, VoidWave moves on to a similar track instead of restarting the same song. Adds a one-time rating prompt, with the smoother scrolling and adaptive Liquid Glass work kept.",
  "assets": [
    {
      "name": "VoidWave-v5.5.3-universal.apk",
      "url": "https://abhinavzmp.bond/voidwave/VoidWave-v5.5.3-universal.apk",
      "size": 43698292,
      "sha256": "847d3e2884ce96707c361629a05bcdc77bec9938b15a0fe8b534bdee1a2cd36a"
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
