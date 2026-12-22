package com.activity.butabu.fragments

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.activity.butabu.R
import com.activity.butabu.databinding.FragmentAddWordBinding
import com.activity.butabu.dataclasses.Words
import com.activity.butabu.objects.FireStoreRepository

class AddWordFragment : Fragment() {
    private var _binding: FragmentAddWordBinding? = null
    private val binding get() = _binding!!
    private val navController by lazy { findNavController() }
    private var isSaving = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddWordBinding.inflate(inflater, container, false)
        isSaving = false

        setListeners()
        setupDropDowns(requireContext())

        return binding.root
    }

    override fun onResume() {
        super.onResume()
        setupDropDowns(requireContext())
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
                if (!isSaving) {
                    addWordToFireStore()
                }
            }
        }
    }

    private fun addWordToFireStore() {
        val category = binding.addCategory.text.toString().trim()
        val mainWord = binding.addMainWord.text.toString().trim()
        val difficulty = binding.difficultyDropdown.text.toString().trim().ifBlank { "sade" }
        val prohibited = listOf(
            binding.addProhibited1.text.toString().trim(),
            binding.addProhibited2.text.toString().trim(),
            binding.addProhibited3.text.toString().trim(),
            binding.addProhibited4.text.toString().trim()
        )

        if (category.isEmpty() || mainWord.isEmpty() || prohibited.any { it.isEmpty() }) {
            Toast.makeText(
                requireContext(),
                "Zəhmət olmasa bütün xanaları doldurun",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        isSaving = true
        binding.saveSettings.isEnabled = false

        val word = Words(
            language = "azerbaycan",
            category = category,
            mainWord = mainWord,
            difficulty = difficulty,
            prohibitedWords = prohibited
        )

        FireStoreRepository().writeData(word) { success, _ ->
            isSaving = false
            if (!isAdded || _binding == null) return@writeData
            binding.saveSettings.isEnabled = true
            val message = if (success) {
                "Söz uğurla əlavə edildi"
            } else {
                "Söz lokal olaraq yadda saxlanıldı"
            }
            Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
            navController.popBackStack()
        }
    }

    private fun setupDropDowns(activityContext: Context) {
        val difficulties = arrayOf("sade", "orta", "cetin")
        val diffAdapter = ArrayAdapter(activityContext, R.layout.drop_down_layout_time, difficulties)
        binding.difficultyDropdown.setAdapter(diffAdapter)

        val categories = arrayOf("Əşya", "Yer", "Yemək", "Heyvan")
        val catAdapter = ArrayAdapter(activityContext, R.layout.drop_down_layout_time, categories)
        binding.addCategory.setAdapter(catAdapter)
    }
}
