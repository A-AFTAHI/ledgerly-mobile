package com.ledgerly.mobile.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.ledgerly.mobile.databinding.ActivityHelpBinding

class HelpActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHelpBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHelpBinding.inflate(layoutInflater)
        setContentView(binding.root)
        // The help page is a static document; JavaScript is left disabled (the default).
        binding.webview.loadUrl("http://10.0.2.2:4100/help")
    }
}
