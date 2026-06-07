package com.viper.browser.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.viper.browser.databinding.FragmentSettingsBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.switchAdBlock.isChecked = true
        binding.switchTrackerBlock.isChecked = true
        binding.switchJavascript.isChecked = true
        binding.switchSaveHistory.isChecked = true

        binding.btnClearHistory.setOnClickListener {
            Toast.makeText(requireContext(), "History cleared", Toast.LENGTH_SHORT).show()
        }
        binding.btnClearCache.setOnClickListener {
            Toast.makeText(requireContext(), "Cache cleared", Toast.LENGTH_SHORT).show()
        }
        binding.btnClearCookies.setOnClickListener {
            Toast.makeText(requireContext(), "Cookies cleared", Toast.LENGTH_SHORT).show()
        }

        binding.tvVersion.text = "Viper Browser v1.0.0"
        binding.tvAbout.text = "Built with ❤️ for privacy"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
