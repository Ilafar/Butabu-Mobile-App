package com.activity.butabu.fragments

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.activity.butabu.R
import com.activity.butabu.databinding.FragmentSettingBinding
import com.activity.butabu.objects.GameProperties

class SettingFragment : Fragment() {
    private var _binding: FragmentSettingBinding? = null
    private val binding get() = _binding!!
    private val navController by lazy { findNavController() }
    private val directions = SettingFragmentDirections
    private val sharedPreferences by lazy {
        requireContext().getSharedPreferences("Settings", Context.MODE_PRIVATE)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingBinding.inflate(inflater, container, false)

        loadSettings()
        timeDropDown(requireContext())
        langDropDown(requireContext())
        setListeners()

        return binding.root
    }

    override fun onResume() {
        super.onResume()
        loadSettings()
        timeDropDown(requireContext())
        langDropDown(requireContext())
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun setListeners() {
        binding.apply {
            backBack.setOnClickListener {
                navController.popBackStack()
            }
            saveSettings.setOnClickListener {
                saveSettings()
                navController.popBackStack()
            }
            goTeams.setOnClickListener {
                saveSettings()
                val action = directions.actionSettingFragmentToTeamsFragment()
                navController.navigate(action)
            }
        }
    }

    private fun saveSettings() {
        val parsedTime = binding.timeEditText.text.toString().trim().toIntOrNull()?.coerceAtLeast(5)
            ?: GameProperties.time
        val parsedPass = binding.passCount.text.toString().trim().toIntOrNull()?.coerceAtLeast(0)
            ?: GameProperties.passCount
        val selectedLanguage = binding.languageDropdown.text.toString().trim()
            .ifBlank { GameProperties.language }

        sharedPreferences.edit().apply {
            putInt("time", parsedTime)
            putInt("passCount", parsedPass)
            putBoolean("warningSound", binding.warningSound.isChecked)
            putString("language", selectedLanguage)
            apply()
        }
        GameProperties.loadSettings(requireContext())
    }

    private fun loadSettings() {
        GameProperties.loadSettings(requireContext())
        binding.timeEditText.setText(GameProperties.time.toString(), false)
        binding.passCount.setText(GameProperties.passCount.toString())
        binding.warningSound.isChecked = GameProperties.warningSound
        binding.languageDropdown.setText(GameProperties.language, false)
    }

    private fun timeDropDown(activityContext: Context) {
        val times = arrayOf("10", "30", "60", "90")
        val adapter = ArrayAdapter(activityContext, R.layout.drop_down_layout_time, times)
        binding.timeEditText.setAdapter(adapter)
    }

    private fun langDropDown(activityContext: Context) {
        val languages = arrayOf("Azərbaycan dili", "English", "Türkçe")
        val adapter = ArrayAdapter(activityContext, R.layout.drop_down_layout_lang, languages)
        binding.languageDropdown.setAdapter(adapter)
    }
}
