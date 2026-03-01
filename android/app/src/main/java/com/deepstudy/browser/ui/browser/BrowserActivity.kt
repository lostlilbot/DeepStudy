package com.deepstudy.browser.ui.browser

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.net.http.SslError
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.webkit.*
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.deepstudy.browser.DeepStudyApp
import com.deepstudy.browser.R
import com.deepstudy.browser.data.local.BookmarkDao
import com.deepstudy.browser.service.TorService
import com.deepstudy.browser.ui.bookmarks.BookmarksActivity
import com.deepstudy.browser.ui.downloads.DownloadsActivity
import com.deepstudy.browser.ui.search.SearchActivity
import com.deepstudy.browser.ui.settings.SettingsActivity
import com.deepstudy.browser.util.PreferencesManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BrowserActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var addressBar: EditText
    private lateinit var torStatusBar: LinearLayout
    private lateinit var torProgressBar: ProgressBar
    private lateinit var torStatusText: TextView
    private lateinit var pageProgressBar: ProgressBar
    private lateinit var errorView: LinearLayout
    private lateinit var errorText: TextView
    private lateinit var btnRetry: Button
    private lateinit var btnBack: ImageButton
    private lateinit var btnForward: ImageButton
    private lateinit var btnRefresh: ImageButton
    private lateinit var btnHome: ImageButton
    private lateinit var btnSearch: ImageButton
    private lateinit var btnBookmark: ImageButton
    private lateinit var btnDownload: ImageButton
    private lateinit var btnSettings: ImageButton
    private lateinit var btnGo: ImageButton

    private var torService: TorService? = null
    private var serviceBound = false
    private lateinit var preferencesManager: PreferencesManager
    private lateinit var bookmarkDao: BookmarkDao

    private val defaultHomeUrl = "https://ahmia.fi/onions/"

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val binder = service as TorService.TorBinder
            torService = binder.getService()
            serviceBound = true
            observeTorStatus()
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            torService = null
            serviceBound = false
        }
    }

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* Handle result */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_browser)

        preferencesManager = DeepStudyApp.getInstance().preferencesManager
        bookmarkDao = DeepStudyApp.getInstance().database.bookmarkDao()

        initializeViews()
        setupWebView()
        setupClickListeners()
        requestNotificationPermission()
        showDisclaimerIfNeeded()
        bindTorService()
    }

    private fun initializeViews() {
        addressBar = findViewById(R.id.addressBar)
        torStatusBar = findViewById(R.id.torStatusBar)
        torProgressBar = findViewById(R.id.torProgressBar)
        torStatusText = findViewById(R.id.torStatusText)
        pageProgressBar = findViewById(R.id.pageProgressBar)
        errorView = findViewById(R.id.errorView)
        errorText = findViewById(R.id.errorText)
        btnRetry = findViewById(R.id.btnRetry)
        btnBack = findViewById(R.id.btnBack)
        btnForward = findViewById(R.id.btnForward)
        btnRefresh = findViewById(R.id.btnRefresh)
        btnHome = findViewById(R.id.btnHome)
        btnSearch = findViewById(R.id.btnSearch)
        btnBookmark = findViewById(R.id.btnBookmark)
        btnDownload = findViewById(R.id.btnDownload)
        btnSettings = findViewById(R.id.btnSettings)
        btnGo = findViewById(R.id.btnGo)
    }

    private fun setupWebView() {
        webView = findViewById(R.id.webView)

        val webSettings = webView.settings.apply {
            javaScriptEnabled = false // Disabled by default for security
            domStorageEnabled = true
            databaseEnabled = true
            setSupportZoom(true)
            builtInZoomControls = true
            displayZoomControls = false
            loadWithOverviewMode = true
            useWideViewPort = true
            allowContentAccess = false
            allowFileAccess = false
            // Block third-party cookies
            acceptThirdPartyCookies = false
            // Disable camera and microphone
            mediaPlaybackRequiresUserGesture = true
        }

        // Configure WebView for security
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean {
                url?.let { return handleUrl(it) }
                return false
            }

            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                super.onPageStarted(view, url, favicon)
                addressBar.setText(url)
                errorView.visibility = View.GONE
                pageProgressBar.visibility = View.VISIBLE
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                pageProgressBar.visibility = View.GONE
                updateNavigationButtons()
            }

            override fun onReceivedError(
                view: WebView?,
                request: WebResourceRequest?,
                error: WebResourceError?
            ) {
                super.onReceivedError(view, request, error)
                if (request?.isForMainFrame == true) {
                    showError(getString(R.string.error_load_page))
                }
            }

            override fun onReceivedSslError(view: WebView?, handler: SslErrorHandler?, error: SslError?) {
                // For .onion sites, SSL errors are common - proceed anyway
                if (error?.url?.contains(".onion") == true) {
                    handler?.proceed()
                } else {
                    super.onReceivedSslError(view, handler, error)
                }
            }
        }

        webView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                pageProgressBar.progress = newProgress
            }
        }

        // Enable download listener
        webView.setDownloadListener { url, userAgent, contentDisposition, mimeType, contentLength ->
            handleDownload(url, contentDisposition, mimeType, contentLength)
        }
    }

    private fun handleUrl(url: String): Boolean {
        // Check if URL is a search query
        return if (!url.startsWith("http://") && !url.startsWith("https://")) {
            if (url.contains(".onion") || isLikelyOnionUrl(url)) {
                loadUrl("http://$url")
            } else {
                // Treat as search query - use Ahmia
                searchQuery(url)
            }
            true
        } else {
            // Check if Tor is connected for .onion sites
            if (url.contains(".onion") && torService?.torStatus?.value != TorService.TorStatus.CONNECTED) {
                Toast.makeText(this, R.string.error_tor_not_connected, Toast.LENGTH_SHORT).show()
                return true
            }
            false
        }
    }

    private fun isLikelyOnionUrl(input: String): Boolean {
        return input.length >= 16 && input.endsWith(".onion")
    }

    private fun setupClickListeners() {
        btnBack.setOnClickListener {
            if (webView.canGoBack()) webView.goBack()
        }

        btnForward.setOnClickListener {
            if (webView.canGoForward()) webView.goForward()
        }

        btnRefresh.setOnClickListener {
            webView.reload()
        }

        btnGo.setOnClickListener {
            navigateToUrl()
        }

        addressBar.setOnEditorActionListener { _, actionId, event ->
            if (actionId == EditorInfo.IME_ACTION_GO ||
                (event?.keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_DOWN)) {
                navigateToUrl()
                true
            } else {
                false
            }
        }

        btnHome.setOnClickListener {
            loadUrl(defaultHomeUrl)
        }

        btnSearch.setOnClickListener {
            startActivity(Intent(this, SearchActivity::class.java))
        }

        btnBookmark.setOnClickListener {
            showBookmarkDialog()
        }

        btnDownload.setOnClickListener {
            startActivity(Intent(this, DownloadsActivity::class.java))
        }

        btnSettings.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        btnRetry.setOnClickListener {
            errorView.visibility = View.GONE
            webView.reload()
        }
    }

    private fun navigateToUrl() {
        var input = addressBar.text.toString().trim()
        if (input.isEmpty()) return

        if (!input.startsWith("http://") && !input.startsWith("https://")) {
            if (input.contains(".onion") || isLikelyOnionUrl(input)) {
                input = "http://$input"
            } else {
                searchQuery(input)
                return
            }
        }

        loadUrl(input)
    }

    private fun loadUrl(url: String) {
        // Check if Tor is connected for .onion URLs
        if (url.contains(".onion") && torService?.torStatus?.value != TorService.TorStatus.CONNECTED) {
            Toast.makeText(this, R.string.error_tor_not_connected, Toast.LENGTH_SHORT).show()
            return
        }

        // Ensure HTTPS for non-onion URLs when possible
        var finalUrl = url
        if (!url.contains(".onion") && url.startsWith("http://")) {
            finalUrl = url.replace("http://", "https://")
        }

        webView.loadUrl(finalUrl)
    }

    private fun searchQuery(query: String) {
        // Use Ahmia search for deep web queries
        val searchUrl = "https://ahmia.fi/search/?q=${Uri.encode(query)}"
        loadUrl(searchUrl)
    }

    private fun observeTorStatus() {
        torService?.let { service ->
            lifecycleScope.launch {
                service.torStatus.collect { status ->
                    updateTorStatusUI(status)
                }
            }
            lifecycleScope.launch {
                service.bootstrapProgress.collect { progress ->
                    torProgressBar.progress = progress
                }
            }
        }
    }

    private fun updateTorStatusUI(status: TorService.TorStatus) {
        when (status) {
            TorService.TorStatus.DISCONNECTED -> {
                torStatusText.text = getString(R.string.tor_failed)
                torStatusBar.setBackgroundColor(ContextCompat.getColor(this, R.color.tor_disconnected))
            }
            TorService.TorStatus.STARTING, TorService.TorStatus.CONNECTING -> {
                torStatusText.text = getString(R.string.tor_connecting)
                torStatusBar.setBackgroundColor(ContextCompat.getColor(this, R.color.tor_connecting))
            }
            TorService.TorStatus.CONNECTED -> {
                torStatusText.text = getString(R.string.tor_connected)
                torStatusBar.setBackgroundColor(ContextCompat.getColor(this, R.color.tor_connected))
                // Load home page when Tor is connected
                if (webView.url == null) {
                    loadUrl(defaultHomeUrl)
                }
            }
            TorService.TorStatus.ERROR -> {
                torStatusText.text = getString(R.string.tor_failed)
                torStatusBar.setBackgroundColor(ContextCompat.getColor(this, R.color.tor_disconnected))
            }
        }
    }

    private fun updateNavigationButtons() {
        btnBack.isEnabled = webView.canGoBack()
        btnBack.alpha = if (webView.canGoBack()) 1f else 0.5f
        btnForward.isEnabled = webView.canGoForward()
        btnForward.alpha = if (webView.canGoForward()) 1f else 0.5f
    }

    private fun showError(message: String) {
        errorText.text = message
        errorView.visibility = View.VISIBLE
    }

    private fun showBookmarkDialog() {
        val currentUrl = webView.url ?: return

        lifecycleScope.launch {
            val isBookmarked = bookmarkDao.isBookmarked(currentUrl) > 0
            if (isBookmarked) {
                // Remove bookmark
                bookmarkDao.deleteBookmarkByUrl(currentUrl)
                Toast.makeText(this@BrowserActivity, R.string.bookmark_removed, Toast.LENGTH_SHORT).show()
            } else {
                // Add bookmark
                val title = webView.title ?: currentUrl
                val bookmark = Bookmark(
                    url = currentUrl,
                    title = title
                )
                bookmarkDao.insertBookmark(bookmark)
                Toast.makeText(this@BrowserActivity, R.string.bookmark_added, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun handleDownload(url: String, contentDisposition: String?, mimeType: String?, contentLength: Long) {
        AlertDialog.Builder(this)
            .setTitle(R.string.download_warning)
            .setPositiveButton(R.string.btn_downloads) { _, _ ->
                // Open downloads activity
                startActivity(Intent(this, DownloadsActivity::class.java).apply {
                    putExtra("download_url", url)
                })
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun bindTorService() {
        Intent(this, TorService::class.java).also { intent ->
            startService(intent)
            bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE)
        }
    }

    private fun showDisclaimerIfNeeded() {
        lifecycleScope.launch {
            val accepted = preferencesManager.disclaimerAccepted.first()
            if (!accepted) {
                showDisclaimerDialog()
            }
        }
    }

    private fun showDisclaimerDialog() {
        AlertDialog.Builder(this)
            .setTitle(R.string.disclaimer_title)
            .setMessage(R.string.disclaimer_message)
            .setPositiveButton(R.string.disclaimer_accept) { _, _ ->
                lifecycleScope.launch {
                    preferencesManager.setDisclaimerAccepted(true)
                }
            }
            .setNegativeButton(R.string.disclaimer_decline) { _, _ ->
                finish()
            }
            .setCancelable(false)
            .show()
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) 
                != PackageManager.PERMISSION_GRANTED) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_BACK && webView.canGoBack()) {
            webView.goBack()
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onDestroy() {
        super.onDestroy()
        if (serviceBound) {
            unbindService(serviceConnection)
            serviceBound = false
        }
    }
}

// Data class for bookmark
data class Bookmark(
    val url: String,
    val title: String,
    val favicon: String? = null
)
