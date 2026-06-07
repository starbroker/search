package com.viper.browser.utils

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.CopyOnWriteArraySet
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AdBlocker @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val blockedDomains = CopyOnWriteArraySet<String>()
    private val blockedKeywords = setOf(
        "doubleclick.net", "googlesyndication.com", "googleadservices.com",
        "adservice.google", "amazon-adsystem.com", "ads.yahoo.com",
        "advertising.com", "outbrain.com", "taboola.com", "scorecardresearch.com",
        "quantserve.com", "moatads.com", "adnxs.com", "rubiconproject.com",
        "openx.net", "pubmatic.com", "criteo.com", "yieldmanager.com",
        "mediaplex.com", "fastclick.net", "adroll.com", "smartadserver.com",
        "casalemedia.com", "33across.com", "spotxchange.com", "lijit.com",
        "undertone.com", "mathtag.com", "convertmedia.com", "intellitxt.com",
        "vibrantmedia.com", "kontera.com", "clickbooth.com", "zedo.com",
        "adbrite.com", "tribal-fusion.com", "traffiq.com", "trafficleader.com",
        "buysellads.com", "carbonads.com", "adsafeprotected.com",
        "doubleverify.com", "moatpixel.com", "adsrvr.org", "turn.com",
        "bidswitch.net", "appnexus.com", "tradedesk.net", "thetradedesk.com",
        // Tracker domains
        "facebook.com/tr", "connect.facebook.net", "graph.facebook.com",
        "analytics.twitter.com", "static.ads-twitter.com",
        "linkedin.com/px", "snap.com/ad", "pinterest.com/ct",
        "tiktok.com/i18n", "bat.bing.com", "c.clarity.ms",
        "hotjar.com", "mouseflow.com", "inspectlet.com", "fullstory.com",
        "logrocket.com", "heap.io", "mixpanel.com", "amplitude.com",
        "segment.com", "segment.io", "intercom.io", "intercomcdn.com",
        "hubspot.com", "hubspot.net", "marketo.com", "marketo.net",
        "pardot.com", "eloqua.com", "salesforce.com/b",
        "googletagmanager.com", "googletagservices.com",
        "google-analytics.com", "analytics.google.com",
        "stats.wp.com", "pixel.wp.com", "pixels.shareasale.com",
        "widgets.pinterest.com", "platform.twitter.com/widgets"
    )

    init {
        // Load built-in block list from assets
        CoroutineScope(Dispatchers.IO).launch {
            loadBuiltInList()
        }
    }

    private fun loadBuiltInList() {
        // Load from assets/adblock_hosts.txt if present
        try {
            context.assets.open("adblock_hosts.txt").bufferedReader().use { reader ->
                reader.forEachLine { line ->
                    val trimmed = line.trim()
                    if (trimmed.isNotEmpty() && !trimmed.startsWith("#")) {
                        // Hosts file format: "0.0.0.0 domain.com" or just "domain.com"
                        val parts = trimmed.split("\\s+".toRegex())
                        val domain = if (parts.size >= 2) parts[1] else parts[0]
                        if (domain.isNotBlank() && domain != "localhost") {
                            blockedDomains.add(domain.lowercase())
                        }
                    }
                }
            }
        } catch (e: Exception) {
            // Asset not found, use keyword list only
        }

        // Add all keyword-based domains to set too
        blockedDomains.addAll(blockedKeywords)
    }

    fun shouldBlock(url: String): Boolean {
        val urlLower = url.lowercase()

        // Quick keyword scan
        for (keyword in blockedKeywords) {
            if (urlLower.contains(keyword)) return true
        }

        // Domain set scan
        return try {
            val host = java.net.URL(url).host?.lowercase() ?: return false
            blockedDomains.contains(host) ||
            blockedDomains.any { blocked -> host == blocked || host.endsWith(".$blocked") }
        } catch (e: Exception) {
            false
        }
    }

    fun getBlockedDomainCount(): Int = blockedDomains.size

    suspend fun updateFromRemote(listUrl: String) {
        try {
            val client = OkHttpClient()
            val request = Request.Builder().url(listUrl).build()
            val response = client.newCall(request).execute()
            response.body?.string()?.lines()?.forEach { line ->
                val trimmed = line.trim()
                if (trimmed.isNotEmpty() && !trimmed.startsWith("#") && !trimmed.startsWith("!")) {
                    val parts = trimmed.split("\\s+".toRegex())
                    val domain = if (parts.size >= 2) parts[1] else parts[0]
                    if (domain.isNotBlank()) blockedDomains.add(domain.lowercase())
                }
            }
        } catch (e: Exception) {
            // Silently fail
        }
    }
}
