package com.viper.browser.data.repository

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import com.viper.browser.data.BookmarkDao
import com.viper.browser.data.DownloadDao
import com.viper.browser.data.HistoryDao
import com.viper.browser.data.model.BookmarkItem
import com.viper.browser.data.model.DownloadItem
import com.viper.browser.data.model.HistoryItem
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import java.util.Date
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BrowserRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val historyDao: HistoryDao,
    private val downloadDao: DownloadDao,
    private val bookmarkDao: BookmarkDao
) {
    // History
    fun getHistory(): Flow<List<HistoryItem>> = historyDao.getAllHistory()
    suspend fun addHistory(item: HistoryItem) = historyDao.insert(item)
    suspend fun clearHistory() = historyDao.clearAll()
    fun searchHistory(query: String) = historyDao.search(query)

    // Downloads
    fun getDownloads(): Flow<List<DownloadItem>> = downloadDao.getAllDownloads()
    suspend fun addDownload(item: DownloadItem): Long = downloadDao.insert(item)
    suspend fun deleteDownload(id: Long) = downloadDao.delete(id)

    suspend fun startDownload(item: DownloadItem) {
        val downloadManager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        val request = DownloadManager.Request(Uri.parse(item.url)).apply {
            setTitle(item.fileName)
            setDescription("Viper Browser Download")
            setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, item.fileName)
            addRequestHeader("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36")
            setMimeType(item.mimeType)
        }
        downloadManager.enqueue(request)
    }

    // Bookmarks
    fun getBookmarks(): Flow<List<BookmarkItem>> = bookmarkDao.getAllBookmarks()
    suspend fun addBookmark(url: String, title: String) {
        bookmarkDao.insert(BookmarkItem(url = url, title = title, timestamp = Date()))
    }
    suspend fun removeBookmark(id: Long) = bookmarkDao.delete(id)
    suspend fun isBookmarked(url: String): Boolean = bookmarkDao.isBookmarked(url) > 0
}
