package com.viper.browser.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.viper.browser.R
import com.viper.browser.databinding.FragmentHomeBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    data class QuickSite(val name: String, val url: String, val emoji: String, val color: Int)

    private val quickSites = listOf(
        QuickSite("Google", "https://google.com", "🔍", 0xFF4285F4.toInt()),
        QuickSite("YouTube", "https://youtube.com", "▶️", 0xFFFF0000.toInt()),
        QuickSite("Twitter", "https://twitter.com", "🐦", 0xFF1DA1F2.toInt()),
        QuickSite("Reddit", "https://reddit.com", "🤖", 0xFFFF4500.toInt()),
        QuickSite("GitHub", "https://github.com", "💻", 0xFF333333.toInt()),
        QuickSite("Instagram", "https://instagram.com", "📷", 0xFFE1306C.toInt()),
        QuickSite("Wikipedia", "https://wikipedia.org", "📚", 0xFF848484.toInt()),
        QuickSite("Amazon", "https://amazon.com", "🛍️", 0xFFFF9900.toInt())
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupQuickDial()
        setupSearchBar()
    }

    private fun setupQuickDial() {
        val container = binding.quickDialGrid
        container.removeAllViews()
        quickSites.forEach { site ->
            val tileView = layoutInflater.inflate(R.layout.item_quick_dial, container, false)
            tileView.findViewById<android.widget.TextView>(R.id.tvEmoji).text = site.emoji
            tileView.findViewById<android.widget.TextView>(R.id.tvName).text = site.name
            tileView.setOnClickListener {
                navigateToBrowser(site.url)
            }
            container.addView(tileView)
        }
    }

    private fun setupSearchBar() {
        binding.homeSearchBar.setOnEditorActionListener { _, _, _ ->
            val query = binding.homeSearchBar.text.toString().trim()
            if (query.isNotEmpty()) {
                navigateToBrowser("https://www.google.com/search?q=${java.net.URLEncoder.encode(query, "UTF-8")}")
            }
            true
        }
        binding.homeSearchBar.setOnClickListener {
            findNavController().navigate(R.id.browserFragment)
        }
    }

    private fun navigateToBrowser(url: String) {
        val bundle = Bundle().apply { putString("url", url) }
        findNavController().navigate(R.id.browserFragment, bundle)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
