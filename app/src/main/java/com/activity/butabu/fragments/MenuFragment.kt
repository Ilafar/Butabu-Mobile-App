package com.activity.butabu.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.activity.butabu.R
import com.activity.butabu.databinding.FragmentMenuBinding
import com.activity.butabu.objects.FireStoreRepository
import com.activity.butabu.objects.GameProperties

class MenuFragment : Fragment() {
    private var _binding: FragmentMenuBinding? = null
    private val binding get() = _binding!!
    private var isLoadingSolo = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val navController = findNavController()
        _binding = FragmentMenuBinding.inflate(inflater, container, false)
        isLoadingSolo = false

        GameProperties.loadSettings(requireContext())

        binding.play.setOnClickListener {
            if (!isLoadingSolo && navController.currentDestination?.id == R.id.menuFragment) {
                navController.navigate(R.id.action_menuFragment_to_difficultyFragment)
            }
        }
        binding.soloGame.setOnClickListener {
            if (isLoadingSolo) return@setOnClickListener
            isLoadingSolo = true
            binding.loadingSolo.visibility = View.VISIBLE
            FireStoreRepository().fetchDataForSolo(
                onFetchComplete = {
                    isLoadingSolo = false
                    if (!isAdded || _binding == null) return@fetchDataForSolo
                    binding.loadingSolo.visibility = View.INVISIBLE
                    if (navController.currentDestination?.id == R.id.menuFragment) {
                        navController.navigate(R.id.action_menuFragment_to_soloGameFragment)
                    }
                }
            )
        }
        binding.category.setOnClickListener {
            if (!isLoadingSolo && navController.currentDestination?.id == R.id.menuFragment) {
                navController.navigate(R.id.action_menuFragment_to_categoryFragment)
            }
        }
        binding.setting.setOnClickListener {
            if (!isLoadingSolo && navController.currentDestination?.id == R.id.menuFragment) {
                navController.navigate(R.id.action_menuFragment_to_settingFragment)
            }
        }
        binding.info.setOnClickListener {
            if (!isLoadingSolo && navController.currentDestination?.id == R.id.menuFragment) {
                navController.navigate(R.id.action_menuFragment_to_infoFragment)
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
}
