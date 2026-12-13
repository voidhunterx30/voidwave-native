package com.lastwave.app

/**
 * Every public VoidWave destination lives here so a domain or path change is
 * one edit, not a hunt through About, search and the updater.
 *
 * void.dev is the studio; the live site is abhinavzmp.bond. The update manifest
 * is intentionally static JSON: the app only needs a version, release notes and
 * one APK per build variant, with no API tokens or repository dependency.
 */
object VoidDevLinks {
    const val WEBSITE_URL = "https://abhinavzmp.bond/"
    const val PORTFOLIO_URL = "https://abhinavzmp.bond/"
    const val PROJECTS_URL = "https://abhinavzmp.bond/#projects"
    const val VOIDWAVE_URL = "https://abhinavzmp.bond/#projects"
    const val SUPPORT_URL = "https://abhinavzmp.bond/support/"
    const val UPDATE_MANIFEST_URL = "https://abhinavzmp.bond/voidwave/update.json"
    const val UPDATE_PAGE_URL = "https://abhinavzmp.bond/#projects"
}
