package tech.mrcao.news

/**
 * Covers the window until the first real page has painted, or the main
 * document fails and the error page should be shown instead.
 *
 * about:blank does not count as painted content. Once the cover is dismissed
 * it stays down for later navigations.
 */
class LaunchCover {
    private var visible = true
    private var dismissalDelivered = false

    fun isVisible(): Boolean = visible

    /** True only the first time the cover should leave the screen. */
    fun pollDismiss(): Boolean {
        if (visible || dismissalDelivered) return false
        dismissalDelivered = true
        return true
    }

    fun onPageStarted() = Unit

    fun onContentPainted(url: String?) {
        if (url.isNullOrBlank() || url == "about:blank") return
        visible = false
    }

    fun onMainFrameFailed() {
        visible = false
    }

    fun onPageRestored() {
        visible = false
    }
}
