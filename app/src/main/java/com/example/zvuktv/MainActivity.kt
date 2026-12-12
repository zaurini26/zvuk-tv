package com.example.zvuktv

import android.annotation.SuppressLint
import android.app.Activity
import android.os.Bundle
import android.view.KeyEvent
import android.webkit.WebView
import android.webkit.WebViewClient

class MainActivity : Activity() {

    private lateinit var webView: WebView

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        webView = WebView(this)
        setContentView(webView)

        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true

        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                view?.evaluateJavascript(TV_JS, null)
            }
        }

        webView.loadUrl("https://zvuk.com")
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        val js = when (keyCode) {
            KeyEvent.KEYCODE_DPAD_DOWN, KeyEvent.KEYCODE_DPAD_RIGHT -> "tvNext(1)"
            KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_DPAD_LEFT -> "tvNext(-1)"
            KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER -> "tvClick()"
            KeyEvent.KEYCODE_BACK -> {
                if (webView.canGoBack()) {
                    webView.goBack()
                    return true
                }
                return super.onKeyDown(keyCode, event)
            }
            else -> return super.onKeyDown(keyCode, event)
        }
        webView.evaluateJavascript(js, null)
        return true
    }

    companion object {
        // Скрипт для навигации пультом: подсвечивает кликабельные элементы по порядку
        private const val TV_JS = """
(function () {
  if (window.__tvInit) return;
  window.__tvInit = true;

  var style = document.createElement('style');
  style.textContent = '.tv-focus{outline:4px solid #21a038 !important;outline-offset:2px !important;}';
  document.head.appendChild(style);

  var idx = -1;
  var current = null;

  function items() {
    var list = Array.prototype.slice.call(
      document.querySelectorAll('a[href],button,input,[tabindex]:not([tabindex="-1"])')
    );
    return list.filter(function (el) {
      var r = el.getBoundingClientRect();
      return r.width > 0 && r.height > 0;
    }).sort(function (a, b) {
      var ra = a.getBoundingClientRect(), rb = b.getBoundingClientRect();
      if (Math.abs(ra.top - rb.top) > 20) return ra.top - rb.top;
      return ra.left - rb.left;
    });
  }

  function mark(el) {
    if (current) current.classList.remove('tv-focus');
    current = el;
    el.classList.add('tv-focus');
    el.scrollIntoView({block: 'center', behavior: 'smooth'});
  }

  window.tvNext = function (step) {
    var list = items();
    if (!list.length) return;
    idx = (idx + step + list.length) % list.length;
    mark(list[idx]);
  };

  window.tvClick = function () {
    if (current) current.click();
  };
})();
"""
    }
}
