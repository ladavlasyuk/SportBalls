package com.sportballs.app.mkwsmz

import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.ProgressBar
import androidx.activity.ComponentActivity
import com.sportballs.app.mkwsmz.entry.ServiceGate

class PrivacyActivity : ComponentActivity() {
    private lateinit var document: WebView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; fitsSystemWindows = true }
        val back = ImageButton(this).apply {
            setImageResource(android.R.drawable.ic_menu_revert)
            contentDescription = localize(this@PrivacyActivity, "Back")
            setOnClickListener { finish() }
        }
        val size = (48 * resources.displayMetrics.density).toInt()
        root.addView(back, size, size)
        val content = FrameLayout(this)
        root.addView(content, LinearLayout.LayoutParams(-1, 0, 1f))
        val progress = ProgressBar(this)
        document = WebView(this).apply {
            settings.builtInZoomControls = true
            settings.displayZoomControls = false
            webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView, address: String) { progress.visibility = View.GONE }
            }
        }
        content.addView(document)
        content.addView(progress, FrameLayout.LayoutParams(-2, -2, Gravity.CENTER))
        setContentView(root)
        document.loadUrl(ServiceGate.POLICY_ADDRESS)
    }

    override fun onDestroy() {
        (document.parent as FrameLayout).removeView(document)
        document.destroy()
        super.onDestroy()
    }
}
