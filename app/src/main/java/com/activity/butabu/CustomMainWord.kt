package com.activity.butabu

import android.content.Context
import android.graphics.Typeface
import android.text.Editable
import android.text.InputFilter
import android.text.TextWatcher
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import androidx.core.content.ContextCompat
import com.activity.butabu.databinding.FragmentSoloGameBinding

class CustomMainWord {
    private var hintIndex = 0
    val editTextList = mutableListOf<EditText>()

    fun flexibleTextViews(mainWord: String, context: Context, binding: FragmentSoloGameBinding) {
        val density = context.resources.displayMetrics.density
        val letterCount = mainWord.length.coerceAtLeast(1)
        val marginPx = ((if (letterCount > 7) 2.5f else 4f) * density).toInt()
        val textSizeSp = when {
            letterCount >= 10 -> 17f
            letterCount >= 8 -> 20f
            else -> 22f
        }
        val boxWidthPx = (44 * density).toInt()
        val boxHeightPx = (48 * density).toInt()
        val useWeight = letterCount > 6

        for (i in mainWord.indices) {
            val editText = EditText(context)
            editText.setTextColor(ContextCompat.getColor(context, R.color.md_theme_secondary))
            editText.setHintTextColor(ContextCompat.getColor(context, R.color.hero_card_stroke))
            editText.setBackgroundResource(R.drawable.bg_solo_word_correct)
            editText.textSize = textSizeSp
            editText.filters = arrayOf(InputFilter.LengthFilter(1))
            editText.isSingleLine = true
            editText.gravity = Gravity.CENTER
            editText.setTypeface(editText.typeface, Typeface.BOLD)
            editText.textAlignment = View.TEXT_ALIGNMENT_CENTER
            val pad = (2 * density).toInt()
            editText.setPadding(pad, pad, pad, pad)
            editText.setOnClickListener {
                changeEditTextsColor(R.drawable.bg_solo_word_correct)
            }

            val params = if (useWeight) {
                LinearLayout.LayoutParams(0, boxHeightPx, 1f)
            } else {
                LinearLayout.LayoutParams(boxWidthPx, boxHeightPx)
            }
            params.setMargins(marginPx, marginPx, marginPx, marginPx)
            editText.layoutParams = params

            binding.textContainer.addView(editText)
            editTextList.add(editText)

            editText.setOnKeyListener { _, keyCode, event ->
                if (keyCode == KeyEvent.KEYCODE_DEL &&
                    event.action == KeyEvent.ACTION_DOWN &&
                    editText.text.isEmpty() &&
                    i > 0
                ) {
                    editTextList[i - 1].requestFocus()
                    editTextList[i - 1].setText("")
                    true
                } else {
                    false
                }
            }

            editText.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    if (s?.length == 1 && i < editTextList.size - 1) {
                        editTextList[i + 1].requestFocus()
                    } else if (s?.length == 0 && before == 1 && i > 0) {
                        editTextList[i - 1].requestFocus()
                    }
                }
                override fun afterTextChanged(s: Editable?) {}
            })
        }
    }

    fun clearEditTexts(binding: FragmentSoloGameBinding) {
        binding.textContainer.removeAllViews()
        editTextList.clear()
        hintIndex = 0
    }

    fun changeEditTextsColor(background: Int) {
        for (editText in editTextList) {
            editText.setBackgroundResource(background)
        }
    }

    fun giveHint(word: String) {
        while (hintIndex < word.length && hintIndex < editTextList.size) {
            val expected = word[hintIndex].toString()
            val current = editTextList[hintIndex].text.toString()
            if (!current.equals(expected, ignoreCase = true)) {
                editTextList[hintIndex].setText(expected)
                hintIndex++
                return
            }
            hintIndex++
        }
    }

    fun getCombinedWord(): String {
        val combinedWord = StringBuilder()
        for (editText in editTextList) {
            combinedWord.append(editText.text.toString())
        }
        return combinedWord.toString().trim()
    }
}
