package com.deepstudy.browser.ui.bookmarks

import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.deepstudy.browser.DeepStudyApp
import com.deepstudy.browser.R
import com.deepstudy.browser.data.local.BookmarkDao
import com.deepstudy.browser.data.model.Bookmark
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class BookmarksActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var emptyView: TextView
    private lateinit var bookmarkDao: BookmarkDao
    private lateinit var adapter: BookmarkAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_bookmarks)

        bookmarkDao = DeepStudyApp.getInstance().database.bookmarkDao()

        initializeViews()
        setupRecyclerView()
        loadBookmarks()
    }

    private fun initializeViews() {
        recyclerView = findViewById(R.id.bookmarksRecyclerView)
        emptyView = findViewById(R.id.emptyView)
    }

    private fun setupRecyclerView() {
        adapter = BookmarkAdapter(
            onItemClick = { bookmark ->
                // Return bookmark URL to caller
                setResult(RESULT_OK, intent.putExtra("bookmark_url", bookmark.url))
                finish()
            },
            onDeleteClick = { bookmark ->
                deleteBookmark(bookmark)
            }
        )
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
    }

    private fun loadBookmarks() {
        lifecycleScope.launch {
            bookmarkDao.getAllBookmarks().collectLatest { bookmarks ->
                if (bookmarks.isEmpty()) {
                    emptyView.visibility = View.VISIBLE
                    recyclerView.visibility = View.GONE
                } else {
                    emptyView.visibility = View.GONE
                    recyclerView.visibility = View.VISIBLE
                    adapter.submitList(bookmarks)
                }
            }
        }
    }

    private fun deleteBookmark(bookmark: Bookmark) {
        lifecycleScope.launch {
            bookmarkDao.deleteBookmark(bookmark)
            Toast.makeText(this@BookmarksActivity, R.string.bookmark_removed, Toast.LENGTH_SHORT).show()
        }
    }
}
