package tech.mrcao.news

import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen

class MainActivity : AppCompatActivity() {
    private lateinit var webView: WebView
    private lateinit var splash: View
    private val launchCover = LaunchCover()

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        webView = findViewById(R.id.webview)
        splash = findViewById(R.id.splash)

        val settings: WebSettings = webView.settings
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        webView.setBackgroundColor(getColor(R.color.splash_background))

        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(
                view: WebView,
                request: WebResourceRequest
            ): Boolean {
                val url = request.url.toString()
                if (UrlPolicy.shouldOpenExternally(url)) {
                    openExternal(url)
                    return true
                }
                return false
            }

            override fun onPageStarted(view: WebView, url: String, favicon: Bitmap?) {
                launchCover.onPageStarted()
                syncSplash()
            }

            override fun onPageCommitVisible(view: WebView, url: String) {
                launchCover.onContentPainted(url)
                syncSplash()
            }

            override fun onPageFinished(view: WebView, url: String) {
                launchCover.onContentPainted(url)
                syncSplash()
            }

            override fun onReceivedError(
                view: WebView,
                request: WebResourceRequest,
                error: WebResourceError
            ) {
                if (request.isForMainFrame) {
                    launchCover.onMainFrameFailed()
                    syncSplash()
                    view.loadDataWithBaseURL(
                        null,
                        ERROR_HTML,
                        "text/html",
                        "utf-8",
                        null
                    )
                }
            }
        }

        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    if (webView.canGoBack()) webView.goBack() else finish()
                }
            }
        )

        if (savedInstanceState == null) {
            webView.loadUrl(START_URL)
        } else {
            val restored = webView.restoreState(savedInstanceState)
            if (restored == null) {
                webView.loadUrl(START_URL)
            } else {
                launchCover.onPageRestored()
                syncSplash()
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        webView.saveState(outState)
    }

    private fun syncSplash() {
        if (!launchCover.pollDismiss()) return
        splash.animate()
            .alpha(0f)
            .setDuration(SPLASH_FADE_MS)
            .withEndAction {
                splash.visibility = View.GONE
            }
    }

    private fun openExternal(url: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (_: ActivityNotFoundException) {
            // No handler for mailto/tel. Stay on the current page.
        }
    }

    companion object {
        const val START_URL = "https://news.mrcao.tech"
        private const val SPLASH_FADE_MS = 220L
        private val ERROR_HTML = """
            <!DOCTYPE html><html><body style="font-family:sans-serif;padding:24px;text-align:center">
            <p>加载失败，请检查网络后重试。</p>
            <p><a href="$START_URL">重试</a></p>
            </body></html>
        """.trimIndent()
    }
}
