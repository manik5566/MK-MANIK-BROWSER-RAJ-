package com.mkvip.rajbrowser

import android.app.Activity
import android.os.Bundle
import android.webkit.*
import android.view.View
import android.view.ViewGroup
import android.widget.*
import android.content.Intent
import android.net.Uri
import android.graphics.Color

class MainActivity : Activity() {
    private val views = mutableListOf<WebView>()
    private var selected = 0
    private lateinit var container: FrameLayout
    private lateinit var status: TextView
    private val pickZip = 4102

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(10,10,10)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(Color.rgb(12,12,12)) }
        val title = TextView(this).apply { text = "👑  MK VIP RAJ BROWSER"; textSize = 20f; setTextColor(Color.WHITE); setPadding(16,18,16,18) }
        root.addView(title)
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        for (i in 0..3) {
            val b = Button(this).apply { text = "ID ${i+1}"; setOnClickListener { showTab(i) } }
            row.addView(b, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        }
        root.addView(row)
        val actions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val import = Button(this).apply { text = "Import ZIP"; setOnClickListener { openZipPicker() } }
        val reload = Button(this).apply { text = "Reload"; setOnClickListener { views.getOrNull(selected)?.reload() } }
        actions.addView(import, LinearLayout.LayoutParams(0, -2, 1f))
        actions.addView(reload, LinearLayout.LayoutParams(0, -2, 1f))
        root.addView(actions)
        status = TextView(this).apply { text = "ZIP importer ready • Extension execution requires a compatible extension engine"; setTextColor(Color.LTGRAY); setPadding(12,8,12,8) }
        root.addView(status)
        container = FrameLayout(this)
        root.addView(container, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
        repeat(4) { index ->
            val w = WebView(this)
            w.settings.javaScriptEnabled = true
            w.settings.domStorageEnabled = true
            w.settings.mediaPlaybackRequiresUserGesture = false
            w.webChromeClient = object : WebChromeClient() {
                override fun onPermissionRequest(request: PermissionRequest) {
                    runOnUiThread { request.grant(request.resources) }
                }
            }
            w.webViewClient = WebViewClient()
            w.loadUrl("https://www.messenger.com/")
            views.add(w)
        }
        showTab(0)
    }

    private fun showTab(index: Int) {
        selected = index
        container.removeAllViews()
        container.addView(views[index], FrameLayout.LayoutParams(-1,-1))
        status.text = "Account ${index+1} • আলাদা WebView session"
    }

    private fun openZipPicker() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "application/zip"
        }
        startActivityForResult(intent, pickZip)
    }

    @Deprecated("Deprecated in Android API")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == pickZip && resultCode == RESULT_OK) {
            val uri: Uri = data?.data ?: return
            contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            status.text = "ZIP selected: ${uri.lastPathSegment}. নিরাপদে পরীক্ষা/ইনস্টল করার জন্য compatible extension engine প্রয়োজন।"
        }
    }

    override fun onBackPressed() {
        val w = views.getOrNull(selected)
        if (w?.canGoBack() == true) w.goBack() else super.onBackPressed()
    }

    override fun onDestroy() {
        views.forEach { it.destroy() }
        super.onDestroy()
    }
}
