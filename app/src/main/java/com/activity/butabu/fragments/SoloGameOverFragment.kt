package com.activity.butabu.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.activity.butabu.R
import com.activity.butabu.databinding.FragmentSoloGameOverBinding
import com.activity.butabu.objects.WordCounts
import com.activity.butabu.objects.WordCounts.cancelledWord
import com.activity.butabu.objects.WordCounts.correctWord
import com.activity.butabu.objects.WordCounts.nextWord

class SoloGameOverFragment : Fragment() {
    private var _binding: FragmentSoloGameOverBinding? = null
    private val binding get() = _binding!!
    private val navController by lazy { findNavController() }
    private lateinit var onBackPressCallback: OnBackPressedCallback

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSoloGameOverBinding.inflate(inflater, container, false)

        onBackPressCallback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                WordCounts.reset()
                navController.navigate(R.id.action_soloGameOverFragment_to_menuFragment)
            }
        }
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, onBackPressCallback)
        binding.apply {
            backBack.setOnClickListener {
                WordCounts.reset()
                navController.navigate(R.id.action_soloGameOverFragment_to_menuFragment)
            }
            playAgain.setOnClickListener {
                WordCounts.reset()
                navController.popBackStack()
            }
            finalCancelled.text = cancelledWord.toString()
            finalNext.text = nextWord.toString()
            finalCorrect.text = correctWord.toString()
        }
        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
