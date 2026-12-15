package com.retro.lacartoons

import android.annotation.SuppressLint
import android.graphics.Color
import android.net.http.SslError
import android.os.Bundle
import android.view.View
import android.webkit.SslErrorHandler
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
        webView.setBackgroundColor(Color.BLACK)
        setContentView(webView)

        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            mediaPlaybackRequiresUserGesture = false
            useWideViewPort = true
            loadWithOverviewMode = true
            mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
            setSupportMultipleWindows(false)
            userAgentString = "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36"
        }

        webView.webViewClient = object : WebViewClient() {
            // Permite certificados SSL antiguos sin quedarse en blanco
            @SuppressLint("WebViewClientOnReceivedSslError")
            override fun onReceivedSslError(view: WebView?, handler: SslErrorHandler?, error: SslError?) {
                handler?.proceed()
            }

            // Solo evita salir de lacartoons.com al tocar un anuncio
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                val url = request?.url?.toString() ?: return false
                return !url.contains("lacartoons.com")
            }

            // Oculta visualmente solo los carteles flotantes sin romper el reproductor
            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                val ocultarBannersJS = """
                    javascript:(function() {
                        setInterval(function() {
                            var divs = document.querySelectorAll('div, aside');
                            for (var i = 0; i < divs.length; i++) {
                                var estilo = window.getComputedStyle(divs[i]);
                                var texto = divs[i].innerText || '';
                                if ((estilo.position === 'fixed' || estilo.position === 'sticky') && 
                                    !divs[i].querySelector('video') && 
                                    !divs[i].querySelector('iframe') &&
                                    (texto.includes('bono') || texto.includes('Felicitaciones') || texto.includes('aprobado'))) {
                                    divs[i].style.display = 'none';
                                }
                            }
                        }, 1500);
                    })()
                """.trimIndent()
                view?.evaluateJavascript(ocultarBannersJS, null)
            }
        }

        // Habilita la pantalla completa en el reproductor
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

        // Botón atrás del teléfono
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

        // Recuerda agregar www. después de https://
        webView.loadUrl("https://www.lacartoons.com")
    }
}
