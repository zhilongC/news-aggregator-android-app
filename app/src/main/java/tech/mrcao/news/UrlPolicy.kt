package tech.mrcao.news

import java.net.URI

/**
 * Decides which navigations stay inside the WebView.
 *
 * Every http and https URL stays in-app, including links to other hosts.
 * Only non-http schemes (mailto, tel, and anything unparsable) may leave the app.
 */
object UrlPolicy {
    private val SAME_HOSTS = setOf("news.mrcao.tech", "www.news.mrcao.tech")

    fun isSameHost(url: String): Boolean {
        val host = parse(url)?.host?.lowercase() ?: return false
        return host in SAME_HOSTS
    }

    fun shouldOpenExternally(url: String): Boolean {
        val scheme = parse(url)?.scheme?.lowercase()
        return scheme != "http" && scheme != "https"
    }

    private fun parse(url: String): URI? {
        return try {
            URI(url)
        } catch (_: Exception) {
            null
        }
    }
}
