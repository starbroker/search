package com.viper.browser.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "history")
data class HistoryItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val url: String,
    val title: String,
    val timestamp: Date,
    val favicon: String? = null
)

@Entity(tableName = "downloads")
data class DownloadItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val url: String,
    val fileName: String,
    val mimeType: String,
    val size: Long = 0,
    val downloadedSize: Long = 0,
    val status: String = "pending", // pending, downloading, completed, failed, paused
    val localPath: String? = null,
    val timestamp: Date
)

@Entity(tableName = "bookmarks")
data class BookmarkItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val url: String,
    val title: String,
    val favicon: String? = null,
    val timestamp: Date
)
