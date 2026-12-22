package com.activity.butabu.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.activity.butabu.R
import com.activity.butabu.databinding.FragmentDifficultyBinding
import com.activity.butabu.objects.FireStoreRepository
import com.activity.butabu.objects.GameProperties

class DifficultyFragment : Fragment() {
    private var _binding: FragmentDifficultyBinding? = null
    private val binding get() = _binding!!
    private val navController by lazy { findNavController() }
    private var isLoading = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDifficultyBinding.inflate(inflater, container, false)
        isLoading = false
        GameProperties.loadSettings(requireContext())

        setListeners()

        binding.apply {
            val levelButtons = listOf(sade, orta, cetin)
            levelButtons.forEach { view ->
                view.setOnClickListener { button ->
                    if (isLoading) return@setOnClickListener
                    isLoading = true
                    loading.visibility = View.VISIBLE
                    FireStoreRepository().fetchData(
                        searchWith = "difficulty",
                        searchValue = "${button.tag}",
                        onFetchComplete = {
                            isLoading = false
                            if (!isAdded || _binding == null) return@fetchData
                            binding.loading.visibility = View.INVISIBLE
                            if (navController.currentDestination?.id == R.id.difficultyFragment) {
                                navController.navigate(R.id.action_difficultyFragment_to_gameFragment)
                            }
                        }
                    )
                }
            }
        }
        return binding.root
    }

    override fun onResume() {
        super.onResume()
        GameProperties.loadSettings(requireContext())
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun setListeners() {
        binding.apply {
            geri.setOnClickListener {
                navController.popBackStack()
            }
            parametrler.setOnClickListener {
                if (!isLoading && navController.currentDestination?.id == R.id.difficultyFragment) {
                    navController.navigate(R.id.action_difficultyFragment_to_settingFragment)
                }
            }
        }
    }
}
