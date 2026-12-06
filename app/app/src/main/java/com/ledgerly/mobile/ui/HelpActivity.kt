package com.ledgerly.mobile.ui

import android.annotation.SuppressLint
import android.os.Bundle
import android.webkit.JavascriptInterface
import androidx.appcompat.app.AppCompatActivity
import com.ledgerly.mobile.ServiceLocator
import com.ledgerly.mobile.databinding.ActivityHelpBinding

class HelpActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHelpBinding

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHelpBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val settings = binding.webview.settings
        settings.javaScriptEnabled = true
        settings.allowFileAccess = true
        settings.allowFileAccessFromFileURLs = true
        settings.allowUniversalAccessFromFileURLs = true
        binding.webview.addJavascriptInterface(Bridge(), "LedgerlyApp")

        val url = intent.data?.getQueryParameter("url")
            ?: intent.getStringExtra("url")
            ?: (com.ledgerly.mobile.BuildConfig.BACKEND_BASE_URL + "help")
        binding.webview.loadUrl(url)
    }

    inner class Bridge {
        @JavascriptInterface
        fun getToken(): String = ServiceLocator.session.token ?: ""

        @JavascriptInterface
        fun getAccount(): String = ServiceLocator.session.userEmail ?: ""
    }
}
