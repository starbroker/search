package com.viper.browser.ui.downloads

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.viper.browser.data.model.DownloadItem
import com.viper.browser.data.repository.BrowserRepository
import com.viper.browser.databinding.ItemDownloadBinding
import com.viper.browser.utils.UrlUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

// ViewModel
@HiltViewModel
class DownloadsViewModel @Inject constructor(
    private val repository: BrowserRepository
) : ViewModel() {

    val downloads = repository.getDownloads()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun deleteDownload(id: Long) {
        viewModelScope.launch {
            repository.deleteDownload(id)
        }
    }
}

// Adapter
class DownloadsAdapter(
    private val onOpenClick: (DownloadItem) -> Unit,
    private val onDeleteClick: (DownloadItem) -> Unit,
    private val onShareClick: (DownloadItem) -> Unit
) : ListAdapter<DownloadItem, DownloadsAdapter.ViewHolder>(DIFF_CALLBACK) {

    companion object {
        val DIFF_CALLBACK = object : DiffUtil.ItemCallback<DownloadItem>() {
            override fun areItemsTheSame(a: DownloadItem, b: DownloadItem) = a.id == b.id
            override fun areContentsTheSame(a: DownloadItem, b: DownloadItem) = a == b
        }
    }

    inner class ViewHolder(private val binding: ItemDownloadBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: DownloadItem) {
            binding.tvFileName.text = item.fileName
            binding.tvFileSize.text = if (item.size > 0) UrlUtils.formatFileSize(item.size) else "Unknown size"
            binding.tvStatus.text = item.status.replaceFirstChar { it.uppercase() }

            val statusColor = when (item.status) {
                "completed" -> 0xFF00C853.toInt()
                "failed" -> 0xFFFF1744.toInt()
                "downloading" -> 0xFF2979FF.toInt()
                else -> 0xFF9E9E9E.toInt()
            }
            binding.tvStatus.setTextColor(statusColor)

            val fileIcon = when {
                item.mimeType.startsWith("image/") -> "🖼️"
                item.mimeType.startsWith("video/") -> "🎬"
                item.mimeType.startsWith("audio/") -> "🎵"
                item.mimeType == "application/pdf" -> "📄"
                item.mimeType.contains("zip") || item.mimeType.contains("rar") -> "🗜️"
                item.mimeType.contains("apk") -> "📱"
                else -> "📁"
            }
            binding.tvFileIcon.text = fileIcon

            binding.btnOpen.setOnClickListener { onOpenClick(item) }
            binding.btnDelete.setOnClickListener { onDeleteClick(item) }
            binding.btnShare.setOnClickListener { onShareClick(item) }

            // Show/hide progress
            if (item.status == "downloading" && item.size > 0) {
                binding.progressBar.visibility = android.view.View.VISIBLE
                binding.progressBar.progress = ((item.downloadedSize.toFloat() / item.size) * 100).toInt()
            } else {
                binding.progressBar.visibility = android.view.View.GONE
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemDownloadBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
}
