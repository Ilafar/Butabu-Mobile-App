package com.activity.butabu.fragments

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.activity.butabu.databinding.FragmentTeamsBinding
import com.activity.butabu.objects.GameProperties
import com.activity.butabu.objects.Team1
import com.activity.butabu.objects.Team2

class TeamsFragment : Fragment() {
    private var _binding: FragmentTeamsBinding? = null
    private val binding get() = _binding!!
    private val navController by lazy { findNavController() }
    private val sharedPreferences by lazy {
        requireContext().getSharedPreferences("Settings", Context.MODE_PRIVATE)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTeamsBinding.inflate(inflater, container, false)

        setListeners()
        loadSettings()

        return binding.root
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
            bitdi.setOnClickListener {
                saveSettings()
                navController.popBackStack()
            }
        }
    }

    private fun saveSettings() {
        val t1 = binding.team1Name.text?.toString()?.trim().orEmpty()
        val t2 = binding.team2Name.text?.toString()?.trim().orEmpty()
        val parsedRounds = binding.roundCount.text?.toString()?.trim()?.toIntOrNull()?.coerceAtLeast(1)
            ?: GameProperties.roundTotal

        sharedPreferences.edit().apply {
            if (t1.isNotEmpty()) {
                putString("team1", t1)
            }
            if (t2.isNotEmpty()) {
                putString("team2", t2)
            }
            putInt("roundCount", parsedRounds)
            apply()
        }
        GameProperties.loadSettings(requireContext())
    }

    private fun loadSettings() {
        GameProperties.loadSettings(requireContext())
        binding.apply {
            team1Name.setText(Team1.name)
            team2Name.setText(Team2.name)
            roundCount.setText(GameProperties.roundTotal.toString())
        }
    }
}
