package com.activity.butabu.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.activity.butabu.R
import com.activity.butabu.databinding.FragmentCategoryBinding
import com.activity.butabu.objects.FireStoreRepository
import com.activity.butabu.objects.GameProperties

class CategoryFragment : Fragment() {
    private var _binding: FragmentCategoryBinding? = null
    private val binding get() = _binding!!
    private val navController by lazy { findNavController() }
    private var isLoading = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCategoryBinding.inflate(inflater, container, false)
        isLoading = false
        GameProperties.loadSettings(requireContext())

        setListeners()

        binding.apply {
            val ctgButtons = listOf(thing, place, food, animal)
            ctgButtons.forEach { view ->
                view.setOnClickListener { button ->
                    if (isLoading) return@setOnClickListener
                    isLoading = true
                    loading.visibility = View.VISIBLE
                    FireStoreRepository().fetchData(
                        searchWith = "category",
                        searchValue = "${button.tag}",
                        onFetchComplete = {
                            isLoading = false
                            if (!isAdded || _binding == null) return@fetchData
                            binding.loading.visibility = View.INVISIBLE
                            if (navController.currentDestination?.id == R.id.categoryFragment) {
                                navController.navigate(R.id.action_categoryFragment_to_gameFragment)
                            }
                        }
                    )
                }
            }
        }

        return binding.root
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
            addWord.setOnClickListener {
                if (!isLoading && navController.currentDestination?.id == R.id.categoryFragment) {
                    navController.navigate(R.id.action_categoryFragment_to_addWordFragment)
                }
            }
        }
    }
}
