package tech.mrcao.news

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LaunchCoverTest {
    @Test
    fun staysUpWhileLoadingAndAfterBlankDocument() {
        val cover = LaunchCover()
        assertTrue(cover.isVisible())
        assertFalse(cover.pollDismiss())

        cover.onPageStarted()
        assertTrue(cover.isVisible())

        cover.onContentPainted(null)
        cover.onContentPainted("")
        cover.onContentPainted("about:blank")
        assertTrue(cover.isVisible())
        assertFalse(cover.pollDismiss())
    }

    @Test
    fun dismissesOnceWhenFirstPagePaints() {
        val cover = LaunchCover()
        cover.onPageStarted()
        cover.onContentPainted("https://news.mrcao.tech/")
        assertFalse(cover.isVisible())
        assertTrue(cover.pollDismiss())
        assertFalse(cover.pollDismiss())

        cover.onPageStarted()
        cover.onContentPainted("https://example.com/story")
        assertFalse(cover.isVisible())
        assertFalse(cover.pollDismiss())
    }

    @Test
    fun mainFrameFailureRevealsErrorPage() {
        val cover = LaunchCover()
        cover.onPageStarted()
        cover.onMainFrameFailed()
        assertFalse(cover.isVisible())
        assertTrue(cover.pollDismiss())

        cover.onPageStarted()
        cover.onContentPainted("about:blank")
        assertFalse(cover.isVisible())
        assertFalse(cover.pollDismiss())
    }

    @Test
    fun restoredPageDoesNotKeepTheCover() {
        val cover = LaunchCover()
        cover.onPageRestored()
        assertFalse(cover.isVisible())
        assertTrue(cover.pollDismiss())
    }
}
