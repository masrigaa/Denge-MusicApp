package com.asla.denge.util

/**
 * Utility to convert YouTube & YouTube Music thumbnails to High Definition (HD).
 * Normalizes URLs and provides robust fallbacks for videos, live streams, and music tracks.
 * Eliminates invalid square-query signatures and 404s.
 */
fun toHdThumbnailUrl(url: String?, videoId: String? = null): String {
    val cleanVideoId = videoId?.trim()?.ifBlank { null } ?: extractVideoIdFromUrl(url)

    val rawUrl = url?.trim() ?: ""

    // If it's a YouTube Music album/artist Google CDN URL (high quality album covers)
    if (rawUrl.contains("googleusercontent.com") || rawUrl.contains("ggpht.com")) {
        var hdUrl = rawUrl
        if (hdUrl.startsWith("//")) {
            hdUrl = "https:$hdUrl"
        }
        return hdUrl
            .replace(Regex("=w\\d+-h\\d+[^&?]*"), "=w800-h800-l90-rj")
            .replace(Regex("=s\\d+[^&?]*"), "=s800")
    }

    // For any YouTube video or music video where videoId is available:
    // Prefer maxresdefault.jpg (1280x720, 16:9, no black bars); callers with fallback support
    // should use getThumbnailFallbackChain() to fall back to sddefault/hqdefault on 404.
    if (!cleanVideoId.isNullOrBlank()) {
        return "https://i.ytimg.com/vi/$cleanVideoId/maxresdefault.jpg"
    }

    if (rawUrl.isBlank()) return ""

    var normalized = rawUrl
    if (normalized.startsWith("//")) {
        normalized = "https:$normalized"
    }

    // If ytimg or youtube video URL without known videoId, strip query params to prevent signature mismatch
    if (normalized.contains("ytimg.com") || normalized.contains("youtube.com")) {
        val base = normalized.substringBefore("?")
        return base
            .replace("/default.jpg", "/maxresdefault.jpg")
            .replace("/mqdefault.jpg", "/maxresdefault.jpg")
            .replace("/hqdefault.jpg", "/maxresdefault.jpg")
            .replace("/sddefault.jpg", "/maxresdefault.jpg")
    }

    return normalized
}

/**
 * Returns an ordered list of candidate thumbnail URLs from highest to lowest resolution.
 * For Google CDN album covers (googleusercontent.com / ggpht.com), returns a single HD square URL.
 * For YouTube video thumbnails, returns maxresdefault (1280x720) -> sddefault (640x480) -> hqdefault (480x360).
 */
fun getThumbnailFallbackChain(url: String?, videoId: String? = null): List<String> {
    val rawUrl = url?.trim() ?: ""
    if (rawUrl.contains("googleusercontent.com") || rawUrl.contains("ggpht.com")) {
        return listOf(toHdThumbnailUrl(url, videoId)).filter { it.isNotBlank() }
    }

    val cleanVideoId = videoId?.trim()?.ifBlank { null } ?: extractVideoIdFromUrl(url)
    if (!cleanVideoId.isNullOrBlank()) {
        return listOf(
            "https://i.ytimg.com/vi/$cleanVideoId/maxresdefault.jpg",
            "https://i.ytimg.com/vi/$cleanVideoId/sddefault.jpg",
            "https://i.ytimg.com/vi/$cleanVideoId/hqdefault.jpg",
        )
    }

    val single = toHdThumbnailUrl(url, videoId)
    return if (single.isNotBlank()) listOf(single) else emptyList()
}

/**
 * Returns true when the URL is a 4:3 letterboxed YouTube video thumbnail (sddefault/hqdefault/mqdefault/default/0.jpg)
 * that requires extra center zoom to crop out top/bottom black bars.
 * Returns false for 16:9 maxresdefault.jpg and square album artwork.
 */
fun isLetterboxedYtThumbnailUrl(url: String): Boolean {
    if (!url.contains("ytimg.com") && !url.contains("youtube.com")) return false
    val base = url.substringBefore("?")
    return base.endsWith("/sddefault.jpg") ||
        base.endsWith("/hqdefault.jpg") ||
        base.endsWith("/mqdefault.jpg") ||
        base.endsWith("/default.jpg") ||
        base.endsWith("/0.jpg")
}

/**
 * Extracts 11-character YouTube video ID from various YouTube thumbnail URL patterns.
 */
fun extractVideoIdFromUrl(url: String?): String? {
    if (url.isNullOrBlank()) return null
    val regex = Regex("""/(?:vi|vi_webp)/([a-zA-Z0-9_-]{11})[/.]""")
    val match = regex.find(url)
    return match?.groupValues?.getOrNull(1)
}

/**
 * Reliable fallback thumbnail for any video ID.
 */
fun getFallbackThumbnailUrl(videoId: String?): String {
    if (videoId.isNullOrBlank()) return ""
    return "https://i.ytimg.com/vi/$videoId/hqdefault.jpg"
}

/**
 * Medium quality fallback for smaller cards or fallback loading.
 */
fun getMediumFallbackThumbnailUrl(videoId: String?): String {
    if (videoId.isNullOrBlank()) return ""
    return "https://i.ytimg.com/vi/$videoId/mqdefault.jpg"
}

/**
 * Secondary snapshot fallback for video frames.
 */
fun getVideoFrameFallbackUrl(videoId: String?): String {
    if (videoId.isNullOrBlank()) return ""
    return "https://img.youtube.com/vi/$videoId/0.jpg"
}

