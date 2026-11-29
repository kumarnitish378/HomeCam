package com.example.core

/**
 * Web pages allowed to talk to the camera from a browser (CORS).
 * The access token is still required on every request; this list only decides
 * which pages the browser lets read the camera's answers.
 */
object WebOrigins {
    /** The official web viewer, published from the repo's web/ folder by GitHub Pages. */
    const val WEB_VIEWER_URL = "https://kumarnitish378.github.io/HomeCam/"

    fun isAllowed(origin: String): Boolean {
        val o = origin.trim().lowercase().removeSuffix("/")
        // Any GitHub Pages site, so forks can host their own copy of the viewer
        if (Regex("^https://[a-z0-9-]+\\.github\\.io$").matches(o)) return true
        // Local testing of the viewer page: python -m http.server, etc.
        if (Regex("^https?://(localhost|127\\.0\\.0\\.1)(:\\d{1,5})?$").matches(o)) return true
        return false
    }
}
