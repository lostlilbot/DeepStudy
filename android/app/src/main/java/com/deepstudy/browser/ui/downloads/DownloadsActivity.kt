package com.deepstudy.browser.ui.downloads

import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.deepstudy.browser.DeepStudyApp
import com.deepstudy.browser.R
import com.deepstudy.browser.data.local.DownloadDao
import com.deepstudy.browser.data.model.DownloadItem
import com.deepstudy.browser.data.model.DownloadStatus
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.TimeUnit
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream

class DownloadsActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var emptyView: TextView
    private lateinit var downloadDao: DownloadDao
    private lateinit var adapter: DownloadAdapter
    private lateinit var okHttpClient: OkHttpClient
    private lateinit var executor: ScheduledExecutorService

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_downloads)

        downloadDao = DeepStudyApp.getInstance().database.downloadDao()
        okHttpClient = OkHttpClient.Builder()
            .proxy(java.net.Proxy(java.net.Proxy.Type.SOCKS, java.net.InetSocketAddress("127.0.0.1", 9050)))
            .build()
        executor = Executors.newSingleThreadScheduledExecutor()

        initializeViews()
        setupRecyclerView()
        loadDownloads()
        
        // Check if there's a download URL passed
        intent.getStringExtra("download_url")?.let { url ->
            startDownload(url)
        }
    }

    private fun initializeViews() {
        recyclerView = findViewById(R.id.downloadsRecyclerView)
        emptyView = findViewById(R.id.emptyView)
    }

    private fun setupRecyclerView() {
        adapter = DownloadAdapter(
            onItemClick = { download ->
                openDownload(download)
            },
            onDeleteClick = { download ->
                deleteDownload(download)
            }
        )
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
    }

    private fun loadDownloads() {
        lifecycleScope.launch {
            downloadDao.getAllDownloads().collectLatest { downloads ->
                if (downloads.isEmpty()) {
                    emptyView.visibility = View.VISIBLE
                    recyclerView.visibility = View.GONE
                } else {
                    emptyView.visibility = View.GONE
                    recyclerView.visibility = View.VISIBLE
                    adapter.submitList(downloads)
                }
            }
        }
    }

    private fun startDownload(url: String) {
        // Show warning first
        AlertDialog.Builder(this)
            .setTitle(R.string.download_warning)
            .setPositiveButton(R.string.btn_downloads) { _, _ ->
                performDownload(url)
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun performDownload(url: String) {
        lifecycleScope.launch {
            val fileName = url.substringAfterLast("/").ifEmpty { "download" }
            val downloadItem = DownloadItem(
                url = url,
                fileName = fileName,
                status = DownloadStatus.PENDING
            )
            val id = downloadDao.insertDownload(downloadItem)
            
            // Start async download
            executor.execute {
                try {
                    val request = Request.Builder().url(url).build()
                    val response = okHttpClient.newCall(request).execute()
                    
                    if (response.isSuccessful) {
                        val body = response.body
                        val file = File(getExternalFilesDir(null), fileName)
                        FileOutputStream(file).use { output ->
                            body?.byteStream()?.copyTo(output)
                        }
                        
                        // Update database
                        lifecycleScope.launch {
                            val updated = downloadItem.copy(
                                id = id,
                                status = DownloadStatus.COMPLETED,
                                localPath = file.absolutePath,
                                completedAt = System.currentTimeMillis()
                            )
                            downloadDao.updateDownload(updated)
                        }
                        
                        runOnUiThread {
                            Toast.makeText(this@DownloadsActivity, R.string.download_complete, Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        lifecycleScope.launch {
                            downloadDao.deleteDownloadById(id)
                        }
                        runOnUiThread {
                            Toast.makeText(this@DownloadsActivity, R.string.download_failed, Toast.LENGTH_SHORT).show()
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    lifecycleScope.launch {
                        downloadDao.deleteDownloadById(id)
                    }
                    runOnUiThread {
                        Toast.makeText(this@DownloadsActivity, R.string.download_failed, Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    private fun openDownload(download: DownloadItem) {
        if (download.status == DownloadStatus.COMPLETED && download.localPath != null) {
            // Open file
            Toast.makeText(this, R.string.open_file, Toast.LENGTH_SHORT).show()
        }
    }

    private fun deleteDownload(download: DownloadItem) {
        lifecycleScope.launch {
            download.localPath?.let { path ->
                File(path).delete()
            }
            downloadDao.deleteDownload(download)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        executor.shutdown()
    }
}
