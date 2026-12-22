package com.activity.butabu.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.activity.butabu.R
import com.activity.butabu.databinding.FragmentGameOverBinding
import com.activity.butabu.objects.GameProperties
import com.activity.butabu.objects.Team1
import com.activity.butabu.objects.Team2
import com.activity.butabu.objects.WordCounts

class GameOverFragment : Fragment() {
    private val navController by lazy { findNavController() }
    private var _binding: FragmentGameOverBinding? = null
    private val binding get() = _binding!!
    private lateinit var onBackPressCallback: OnBackPressedCallback

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentGameOverBinding.inflate(inflater, container, false)

        onBackPressCallback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                resetGameState()
                navController.navigate(R.id.action_gameOverFragment_to_difficultyFragment)
            }
        }
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, onBackPressCallback)

        binding.playAgain.setOnClickListener {
            resetGameState()
            navController.popBackStack()
        }
        binding.backBack.setOnClickListener {
            resetGameState()
            navController.navigate(R.id.action_gameOverFragment_to_difficultyFragment)
        }
        binding.apply {
            komanda1.text = Team1.name
            komanda2.text = Team2.name
            komanda1Exit.text = Team1.totalCancelled.toString()
            komanda2Exit.text = Team2.totalCancelled.toString()
            komanda1Next.text = Team1.totalNext.toString()
            komanda2Next.text = Team2.totalNext.toString()
            komanda1Okey.text = Team1.totalCorrect.toString()
            komanda2Okey.text = Team2.totalCorrect.toString()
        }

        binding.teamWon.text = when {
            Team1.totalCorrect > Team2.totalCorrect -> Team1.name
            Team1.totalCorrect == Team2.totalCorrect -> "Bərabərə"
            else -> Team2.name
        }

        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun resetGameState() {
        WordCounts.reset()
        Team1.reset()
        Team2.reset()
        GameProperties.reset()
    }
}
