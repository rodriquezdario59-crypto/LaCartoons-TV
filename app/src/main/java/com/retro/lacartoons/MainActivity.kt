package com.retro.lacartoons

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private var customView: View? = null
    private var customViewCallback: WebChromeClient.CustomViewCallback? = null

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        webView = WebView(this)
        setContentView(webView)

        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            mediaPlaybackRequiresUserGesture = false
            useWideViewPort = true
            loadWithOverviewMode = true
            mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
        }

        // Volvemos a la regla exacta de la primera versión que SÍ te cargó
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                val url = request?.url?.toString() ?: return false
                return if (url.contains("lacartoons.com")) {
                    false
                } else {
                    true
                }
            }

            // Oculta solo el cuadro blanco de abajo ("Tu bono ha sido aprobado")
            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                val limpiar = """
                    setInterval(function() {
                        var nodos = document.querySelectorAll('div, iframe');
                        for (var i = 0; i < nodos.length; i++) {
                            var txt = nodos[i].innerText || '';
                            if (txt.includes('bono') || txt.includes('Felicitaciones')) {
                                nodos[i].style.display = 'none';
                            }
                        }
                    }, 1000);
                """.trimIndent()
                view?.evaluateJavascript(limpiar, null)
            }
        }

        // Pantalla completa en el reproductor
        webView.webChromeClient = object : WebChromeClient() {
            override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                if (customView != null) {
                    onHideCustomView()
                    return
                }
                customView = view
                customViewCallback = callback
                (window.decorView as FrameLayout).addView(customView, FrameLayout.LayoutParams(-1, -1))
                webView.visibility = View.GONE
            }

            override fun onHideCustomView() {
                (window.decorView as FrameLayout).removeView(customView)
                customView = null
                customViewCallback?.onCustomViewHidden()
                webView.visibility = View.VISIBLE
            }
        }

        // Botón atrás
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (customView != null) {
                    webView.webChromeClient?.onHideCustomView()
                } else if (webView.canGoBack()) {
                    webView.goBack()
                } else {
                    finish()
                }
            }
        })

        // Ponemos exactamente la misma dirección con la que te abrió la primera vez
        webView.loadUrl("https://www.lacartoons.com")
    }
}
