package com.deepstudy.browser.ui.downloads

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.deepstudy.browser.R
import com.deepstudy.browser.data.model.DownloadItem
import com.deepstudy.browser.data.model.DownloadStatus

class DownloadAdapter(
    private val onItemClick: (DownloadItem) -> Unit,
    private val onDeleteClick: (DownloadItem) -> Unit
) : ListAdapter<DownloadItem, DownloadAdapter.ViewHolder>(DownloadDiffCallback()) {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val fileNameText: TextView = view.findViewById(R.id.fileNameText)
        val statusText: TextView = view.findViewById(R.id.statusText)
        val progressBar: ProgressBar = view.findViewById(R.id.progressBar)
        val deleteButton: ImageButton = view.findViewById(R.id.deleteButton)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_download, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val download = getItem(position)
        holder.fileNameText.text = download.fileName
        
        when (download.status) {
            DownloadStatus.PENDING -> {
                holder.statusText.text = "Pending"
                holder.progressBar.visibility = View.GONE
            }
            DownloadStatus.DOWNLOADING -> {
                holder.statusText.text = "Downloading..."
                holder.progressBar.visibility = View.VISIBLE
            }
            DownloadStatus.COMPLETED -> {
                holder.statusText.text = "Completed"
                holder.progressBar.visibility = View.GONE
            }
            DownloadStatus.FAILED -> {
                holder.statusText.text = "Failed"
                holder.progressBar.visibility = View.GONE
            }
            else -> {
                holder.statusText.text = "Unknown"
            }
        }
        
        holder.itemView.setOnClickListener {
            onItemClick(download)
        }
        
        holder.deleteButton.setOnClickListener {
            onDeleteClick(download)
        }
    }

    class DownloadDiffCallback : DiffUtil.ItemCallback<DownloadItem>() {
        override fun areItemsTheSame(oldItem: DownloadItem, newItem: DownloadItem): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: DownloadItem, newItem: DownloadItem): Boolean {
            return oldItem == newItem
        }
    }
}
