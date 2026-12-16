package com.example.data.remote

/**
 * Helper parsing URL video untuk mendukung YouTube, Bunny Stream HLS (.m3u8), dan MP4 HTTPS.
 */
object VideoUrlHelper {

    private val YOUTUBE_ID_REGEX = Regex("^[a-zA-Z0-9_-]{11}$")

    fun extractYouTubeVideoId(rawUrl: String): String? {
        val url = rawUrl.trim()
        if (!url.startsWith("https://") && !url.startsWith("http://")) return null

        val withoutProtocol = url.substringAfter("://")
        val hostPart = withoutProtocol.substringBefore("/").substringBefore("?").lowercase()
        val pathAndQuery = "/" + withoutProtocol.substringAfter("/", "")

        val candidate: String? = when {
            hostPart == "youtu.be" || hostPart == "www.youtu.be" -> {
                pathAndQuery.removePrefix("/").substringBefore("/").substringBefore("?")
            }

            hostPart == "youtube.com" ||
                hostPart == "www.youtube.com" ||
                hostPart == "m.youtube.com" ||
                hostPart == "music.youtube.com" ||
                hostPart == "youtube-nocookie.com" ||
                hostPart == "www.youtube-nocookie.com" -> {
                val pathOnly = pathAndQuery.substringBefore("?")
                val queryPart = pathAndQuery.substringAfter("?", "")
                when {
                    pathOnly == "/watch" -> {
                        queryPart.split("&")
                            .firstOrNull { it.startsWith("v=") }
                            ?.removePrefix("v=")
                    }
                    pathOnly.startsWith("/embed/") -> {
                        pathOnly.removePrefix("/embed/").substringBefore("/")
                    }
                    pathOnly.startsWith("/shorts/") -> {
                        pathOnly.removePrefix("/shorts/").substringBefore("/")
                    }
                    pathOnly.startsWith("/live/") -> {
                        pathOnly.removePrefix("/live/").substringBefore("/")
                    }
                    else -> null
                }
            }

            else -> null
        }

        val clean = candidate?.trim()
        return if (clean != null && YOUTUBE_ID_REGEX.matches(clean)) clean else null
    }

    fun isYouTubeUrl(rawUrl: String): Boolean = extractYouTubeVideoId(rawUrl) != null
}
