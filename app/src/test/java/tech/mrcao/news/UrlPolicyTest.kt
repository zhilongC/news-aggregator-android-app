package tech.mrcao.news

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UrlPolicyTest {
    @Test
    fun sameHost_exact() {
        assertTrue(UrlPolicy.isSameHost("https://news.mrcao.tech/"))
        assertTrue(UrlPolicy.isSameHost("https://news.mrcao.tech/foo?x=1"))
    }

    @Test
    fun sameHost_www() {
        assertTrue(UrlPolicy.isSameHost("https://www.news.mrcao.tech/path"))
    }

    @Test
    fun httpAndHttps_stayInWebView() {
        assertFalse(UrlPolicy.isSameHost("https://example.com/a"))
        assertFalse(UrlPolicy.shouldOpenExternally("https://example.com/a"))
        assertFalse(UrlPolicy.shouldOpenExternally("http://example.com/a"))
        assertFalse(UrlPolicy.shouldOpenExternally("https://news.mrcao.tech/"))
        assertFalse(UrlPolicy.shouldOpenExternally("https://NEWS.MRCAO.TECH/x"))
    }

    @Test
    fun external_mailto() {
        assertTrue(UrlPolicy.shouldOpenExternally("mailto:a@b.com"))
        assertFalse(UrlPolicy.isSameHost("mailto:a@b.com"))
    }

    @Test
    fun external_tel() {
        assertTrue(UrlPolicy.shouldOpenExternally("tel:+8613800138000"))
    }

    @Test
    fun caseInsensitiveHost() {
        assertTrue(UrlPolicy.isSameHost("https://NEWS.MRCAO.TECH/x"))
        assertTrue(UrlPolicy.isSameHost("https://Www.News.Mrcao.Tech/path"))
    }

    @Test
    fun emptyOrInvalid_isExternal() {
        assertFalse(UrlPolicy.isSameHost(""))
        assertTrue(UrlPolicy.shouldOpenExternally(""))
        assertFalse(UrlPolicy.isSameHost("not a url"))
        assertTrue(UrlPolicy.shouldOpenExternally("not a url"))
        assertTrue(UrlPolicy.shouldOpenExternally("https://["))
    }
}
