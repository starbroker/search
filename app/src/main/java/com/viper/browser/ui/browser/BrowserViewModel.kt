package com.viper.browser.ui.browser

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.viper.browser.data.model.DownloadItem
import com.viper.browser.data.model.HistoryItem
import com.viper.browser.data.repository.BrowserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.util.Date
import javax.inject.Inject

@HiltViewModel
class BrowserViewModel @Inject constructor(
    private val repository: BrowserRepository
) : ViewModel() {

    private val _isAdBlockEnabled = MutableLiveData(true)
    val isAdBlockEnabled: LiveData<Boolean> = _isAdBlockEnabled

    private val _blockedCount = MutableLiveData(0)
    val blockedCount: LiveData<Int> = _blockedCount

    private val _currentUrl = MutableLiveData<String>()
    val currentUrl: LiveData<String> = _currentUrl

    private val _pageTitle = MutableLiveData<String>()
    val pageTitle: LiveData<String> = _pageTitle

    fun toggleAdBlock() {
        _isAdBlockEnabled.value = !(_isAdBlockEnabled.value ?: true)
        if (_isAdBlockEnabled.value == false) {
            _blockedCount.value = 0
        }
    }

    fun incrementBlockedCount() {
        val current = _blockedCount.value ?: 0
        _blockedCount.postValue(current + 1)
    }

    fun addToHistory(url: String, title: String) {
        viewModelScope.launch {
            repository.addHistory(HistoryItem(url = url, title = title, timestamp = Date()))
        }
    }

    fun startDownload(url: String, contentDisposition: String?, mimeType: String?, contentLength: Long) {
        viewModelScope.launch {
            val fileName = android.webkit.URLUtil.guessFileName(url, contentDisposition, mimeType)
            val downloadItem = DownloadItem(
                url = url,
                fileName = fileName,
                mimeType = mimeType ?: "*/*",
                size = contentLength,
                status = "downloading",
                timestamp = Date()
            )
            repository.addDownload(downloadItem)
            repository.startDownload(downloadItem)
        }
    }
}
