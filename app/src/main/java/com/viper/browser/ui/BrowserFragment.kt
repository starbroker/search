package com.viper.browser.ui

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.net.http.SslError
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.webkit.*
import android.widget.Toast
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.viper.browser.R
import com.viper.browser.databinding.FragmentBrowserBinding
import com.viper.browser.ui.browser.BrowserViewModel
import com.viper.browser.utils.AdBlocker
import com.viper.browser.utils.UrlUtils
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class BrowserFragment : Fragment() {

    private var _binding: FragmentBrowserBinding? = null
    private val binding get() = _binding!!

    private val viewModel: BrowserViewModel by viewModels()

    @Inject
    lateinit var adBlocker: AdBlocker

    private var lastScrollY = 0
    private var isNavVisible = true
    private val hideNavHandler = Handler(Looper.getMainLooper())

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBrowserBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupWebView()
        setupUrlBar()
        setupControls()
        observeViewModel()

        // Load home page or last URL
        val startUrl = arguments?.getString("url") ?: "https://www.google.com"
        loadUrl(startUrl)
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun setupWebView() {
        binding.webView.apply {
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                loadWithOverviewMode = true
                useWideViewPort = true
                builtInZoomControls = true
                displayZoomControls = false
                setSupportZoom(true)
                allowFileAccess = true
                mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                cacheMode = WebSettings.LOAD_DEFAULT
                mediaPlaybackRequiresUserGesture = false
                userAgentString = "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/121.0.0.0 Mobile Safari/537.36"
            }

            webViewClient = ViperWebViewClient()
            webChromeClient = ViperWebChromeClient()

            // Scroll listener for nav bar auto-hide
            setOnScrollChangeListener { _, _, scrollY, _, oldScrollY ->
                handleScroll(scrollY, oldScrollY)
            }

            // Download listener
            setDownloadListener { url, userAgent, contentDisposition, mimetype, contentLength ->
                viewModel.startDownload(url, contentDisposition, mimetype, contentLength)
                Toast.makeText(requireContext(), "Download started", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun handleScroll(scrollY: Int, oldScrollY: Int) {
        val delta = scrollY - oldScrollY
        val activity = requireActivity() as MainActivity

        if (delta > 15 && isNavVisible) {
            // Scrolling down — hide nav
            isNavVisible = false
            activity.hideBottomNav()
            hideUrlBar()
        } else if (delta < -15 && !isNavVisible) {
            // Scrolling up — show nav
            isNavVisible = true
            activity.showBottomNav()
            showUrlBar()
        }
    }

    private fun hideUrlBar() {
        binding.urlBarContainer.animate()
            .translationY(-binding.urlBarContainer.height.toFloat())
            .alpha(0f)
            .setDuration(200)
            .start()
    }

    private fun showUrlBar() {
        binding.urlBarContainer.animate()
            .translationY(0f)
            .alpha(1f)
            .setDuration(200)
            .start()
    }

    private fun setupUrlBar() {
        binding.urlEditText.apply {
            setOnEditorActionListener { _, actionId, _ ->
                if (actionId == EditorInfo.IME_ACTION_GO || actionId == EditorInfo.IME_ACTION_SEARCH) {
                    val input = text.toString().trim()
                    loadUrl(UrlUtils.processInput(input))
                    hideKeyboard()
                    clearFocus()
                    true
                } else false
            }

            setOnFocusChangeListener { _, hasFocus ->
                if (hasFocus) {
                    selectAll()
                    binding.urlEditText.hint = "Search or type URL"
                }
            }
        }

        binding.btnClearUrl.setOnClickListener {
            binding.urlEditText.text?.clear()
        }

        binding.urlEditText.addTextChangedListener {
            binding.btnClearUrl.visibility = if (it.isNullOrEmpty()) View.GONE else View.VISIBLE
        }
    }

    private fun setupControls() {
        binding.btnBack.setOnClickListener {
            if (binding.webView.canGoBack()) binding.webView.goBack()
        }
        binding.btnForward.setOnClickListener {
            if (binding.webView.canGoForward()) binding.webView.goForward()
        }
        binding.btnRefresh.setOnClickListener {
            if (binding.webView.progress < 100) {
                binding.webView.stopLoading()
            } else {
                binding.webView.reload()
            }
        }
        binding.btnShare.setOnClickListener {
            val url = binding.webView.url ?: return@setOnClickListener
            val shareIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(android.content.Intent.EXTRA_TEXT, url)
            }
            startActivity(android.content.Intent.createChooser(shareIntent, "Share URL"))
        }
        binding.btnAdBlock.setOnClickListener {
            viewModel.toggleAdBlock()
        }
    }

    private fun observeViewModel() {
        viewModel.isAdBlockEnabled.observe(viewLifecycleOwner) { enabled ->
            binding.btnAdBlock.setImageResource(
                if (enabled) R.drawable.ic_shield_on else R.drawable.ic_shield_off
            )
            binding.adBlockBadge.visibility = if (enabled) View.VISIBLE else View.GONE
        }

        viewModel.blockedCount.observe(viewLifecycleOwner) { count ->
            binding.adBlockBadge.text = if (count > 99) "99+" else count.toString()
        }
    }

    fun loadUrl(url: String) {
        binding.webView.loadUrl(url)
        binding.urlEditText.setText(url)
    }

    fun canGoBack(): Boolean = binding.webView.canGoBack()
    fun goBack() = binding.webView.goBack()

    private fun hideKeyboard() {
        val imm = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(binding.urlEditText.windowToken, 0)
    }

    inner class ViperWebViewClient : WebViewClient() {

        override fun shouldInterceptRequest(
            view: WebView?,
            request: WebResourceRequest?
        ): WebResourceResponse? {
            val url = request?.url?.toString() ?: return super.shouldInterceptRequest(view, request)

            // Ad/Tracker blocking
            if (viewModel.isAdBlockEnabled.value == true && adBlocker.shouldBlock(url)) {
                viewModel.incrementBlockedCount()
                return WebResourceResponse("text/plain", "utf-8", null)
            }
            return super.shouldInterceptRequest(view, request)
        }

        override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
            super.onPageStarted(view, url, favicon)
            binding.progressBar.visibility = View.VISIBLE
            binding.progressBar.progress = 0
            url?.let { binding.urlEditText.setText(it) }
            updateNavButtons()
        }

        override fun onPageFinished(view: WebView?, url: String?) {
            super.onPageFinished(view, url)
            binding.progressBar.visibility = View.GONE
            url?.let {
                binding.urlEditText.setText(it)
                viewModel.addToHistory(it, view?.title ?: it)
            }
            updateNavButtons()
            // Inject dark mode CSS if enabled
            injectDarkModeIfNeeded()
        }

        override fun onReceivedSslError(
            view: WebView?,
            handler: SslErrorHandler?,
            error: SslError?
        ) {
            // Proceed with SSL errors (for development; in production show warning dialog)
            handler?.cancel()
            Toast.makeText(requireContext(), "SSL Error: ${error?.primaryError}", Toast.LENGTH_SHORT).show()
        }
    }

    inner class ViperWebChromeClient : WebChromeClient() {
        override fun onProgressChanged(view: WebView?, newProgress: Int) {
            binding.progressBar.progress = newProgress
            if (newProgress == 100) {
                binding.progressBar.visibility = View.GONE
            }
        }

        override fun onReceivedTitle(view: WebView?, title: String?) {
            // Update tab title if needed
        }
    }

    private fun injectDarkModeIfNeeded() {
        if (WebViewFeature.isFeatureSupported(WebViewFeature.ALGORITHMIC_DARKENING)) {
            WebSettingsCompat.setAlgorithmicDarkeningAllowed(binding.webView.settings, false)
        }
    }

    private fun updateNavButtons() {
        binding.btnBack.alpha = if (binding.webView.canGoBack()) 1f else 0.4f
        binding.btnForward.alpha = if (binding.webView.canGoForward()) 1f else 0.4f
        val progress = binding.webView.progress
        binding.btnRefresh.setImageResource(
            if (progress < 100) R.drawable.ic_close else R.drawable.ic_refresh
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
