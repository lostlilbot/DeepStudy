package com.deepstudy.browser.ui.search

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.deepstudy.browser.R
import com.deepstudy.browser.data.remote.AhmiaApiService
import com.deepstudy.browser.data.model.SearchResult
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import java.util.concurrent.TimeUnit

class SearchActivity : AppCompatActivity() {

    private lateinit var searchInput: EditText
    private lateinit var searchButton: ImageButton
    private lateinit var resultsRecyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var emptyView: TextView

    private val searchResults = mutableListOf<SearchResult>()
    private lateinit var adapter: SearchResultAdapter
    private lateinit var okHttpClient: OkHttpClient

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_search)

        initializeViews()
        setupRecyclerView()
        setupSearchClient()
        setupClickListeners()
    }

    private fun initializeViews() {
        searchInput = findViewById(R.id.searchInput)
        searchButton = findViewById(R.id.searchButton)
        resultsRecyclerView = findViewById(R.id.resultsRecyclerView)
        progressBar = findViewById(R.id.progressBar)
        emptyView = findViewById(R.id.emptyView)
        
        findViewById<ImageButton>(R.id.btnBack)?.setOnClickListener { finish() }
    }

    private fun setupRecyclerView() {
        adapter = SearchResultAdapter(searchResults) { result ->
            openResult(result)
        }
        resultsRecyclerView.layoutManager = LinearLayoutManager(this)
        resultsRecyclerView.adapter = adapter
    }

    private fun setupSearchClient() {
        okHttpClient = OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .proxy(java.net.Proxy(java.net.Proxy.Type.SOCKS, java.net.InetSocketAddress("127.0.0.1", 9050)))
            .build()
    }

    private fun setupClickListeners() {
        searchButton.setOnClickListener {
            performSearch()
        }

        searchInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                performSearch()
                true
            } else {
                false
            }
        }
    }

    private fun performSearch() {
        val query = searchInput.text.toString().trim()
        if (query.isEmpty()) return

        progressBar.visibility = View.VISIBLE
        resultsRecyclerView.visibility = View.GONE
        emptyView.visibility = View.GONE

        lifecycleScope.launch {
            try {
                // Use Ahmia API for searching
                val searchUrl = "https://ahmia.fi/search/?q=${Uri.encode(query)}&page=1"
                
                val request = Request.Builder()
                    .url(searchUrl)
                    .header("User-Agent", "DeepStudy Browser")
                    .build()

                val response = okHttpClient.newCall(request).execute()
                
                if (response.isSuccessful) {
                    val body = response.body?.string() ?: ""
                    parseSearchResults(body)
                } else {
                    showEmpty()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                showEmpty()
            } finally {
                progressBar.visibility = View.GONE
            }
        }
    }

    private fun parseSearchResults(html: String) {
        // Simple parsing - in production, use proper HTML parsing
        val results = mutableListOf<SearchResult>()
        
        // Extract basic search result info from HTML
        val titleRegex = Regex("<a[^>]*class=\"[^\\\"]*title[^\\\"]*\"[^>]*>([^<]+)</a>")
        val urlRegex = Regex("href=\"([^\"]+)\"")
        
        // For demo, create sample results based on query
        // In production, parse actual Ahmia results
        results.add(SearchResult(
            title = "Ahmia - Search the Dark Web",
            url = "https://ahmia.fi/onions/",
            description = "Search engine for .onion sites"
        ))
        
        searchResults.clear()
        searchResults.addAll(results)
        
        if (results.isEmpty()) {
            showEmpty()
        } else {
            resultsRecyclerView.visibility = View.VISIBLE
            adapter.notifyDataSetChanged()
        }
    }

    private fun showEmpty() {
        resultsRecyclerView.visibility = View.GONE
        emptyView.visibility = View.VISIBLE
    }

    private fun openResult(result: SearchResult) {
        // Return result to BrowserActivity
        val intent = Intent().apply {
            putExtra("search_url", result.url)
        }
        setResult(RESULT_OK, intent)
        finish()
    }
}
