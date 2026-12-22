package com.activity.butabu.fragments

import android.media.MediaPlayer
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.View.GONE
import android.view.View.INVISIBLE
import android.view.View.VISIBLE
import android.view.ViewGroup
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.activity.butabu.CustomAnimations
import com.activity.butabu.CustomCountDownTimer
import com.activity.butabu.CustomMainWord
import com.activity.butabu.QuitWarning
import com.activity.butabu.R
import com.activity.butabu.databinding.FragmentSoloGameBinding
import com.activity.butabu.dataclasses.WordsSolo
import com.activity.butabu.objects.FireStoreRepository
import com.activity.butabu.objects.GameProperties
import com.activity.butabu.objects.Objects
import com.activity.butabu.objects.WordCounts
import com.activity.butabu.objects.WordCounts.cancelledWord
import com.activity.butabu.objects.WordCounts.correctWord
import com.activity.butabu.objects.WordCounts.nextWord
import java.util.Locale
import kotlin.math.roundToInt

class SoloGameFragment : Fragment() {
    private var _binding: FragmentSoloGameBinding? = null
    private val binding get() = _binding!!

    private lateinit var onBackPressCallback: OnBackPressedCallback
    private lateinit var quitWarning: QuitWarning
    private lateinit var customCountDownTimer: CustomCountDownTimer
    private val customAnimations = CustomAnimations()
    private val navController by lazy { findNavController() }

    private var sourceWordList: List<WordsSolo> = emptyList()
    private val sessionWordList = ArrayList<WordsSolo>()
    private var currentWord: WordsSolo? = null

    private val customMainWord = CustomMainWord()
    private var countDownTime = 60
    private var clockTime = 60_000L
    private var progressTime = 60f
    private var secondLeft = 0
    private var warningSoundPlayed = false
    private var isPausedByUser = false
    private var mediaPlayer: MediaPlayer? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSoloGameBinding.inflate(inflater, container, false)
        val context = requireContext()

        GameProperties.loadSettings(context)
        WordCounts.reset()

        countDownTime = GameProperties.time
        clockTime = (countDownTime * 1000).toLong()
        progressTime = (clockTime / 1000).toFloat()
        secondLeft = countDownTime
        warningSoundPlayed = false
        isPausedByUser = false

        sourceWordList = if (FireStoreRepository.wordListSolo.isNotEmpty()) {
            ArrayList(FireStoreRepository.wordListSolo)
        } else {
            ArrayList(Objects.defaultSoloWords)
        }
        sessionWordList.clear()
        sessionWordList.addAll(sourceWordList)

        customCountDownTimer = CustomCountDownTimer(clockTime, 1000)
        quitWarning = QuitWarning(
            context = context,
            customCountDownTimer = customCountDownTimer,
            navController = navController,
            soloGameBinding = binding,
            onResumeCallback = {
                isPausedByUser = false
                _binding?.apply {
                    play.visibility = INVISIBLE
                    pauseSolo.visibility = VISIBLE
                }
            }
        )

        updatePassUi()
        binding.cancelCountSolo.text = "0"
        binding.doneCountSolo.text = "0"

        generateWords()
        setupListeners()
        setupTimer()
        countWord(binding.cancelSolo, binding.cancelCountSolo)
        countWord(binding.nextSolo, binding.nextCountSolo)
        countWord(binding.doneSolo, binding.doneCountSolo)

        return binding.root
    }

    override fun onPause() {
        super.onPause()
        customCountDownTimer.pauseTimer()
    }

    override fun onResume() {
        super.onResume()
        if (!isPausedByUser) {
            customCountDownTimer.resumeTimer()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        customCountDownTimer.destroy()
        quitWarning.dismiss()
        releaseMediaPlayer()
        _binding = null
    }

    private fun releaseMediaPlayer() {
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
    }

    private fun onBackPressedCustom() {
        onBackPressCallback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                quitWarning.showGameOverDialog("solo")
            }
        }
        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner, onBackPressCallback
        )
    }

    private fun setupTimer() {
        onBackPressedCustom()
        customCountDownTimer.onTickListener = { millisUntilFinished ->
            if (_binding != null) {
                val second = (millisUntilFinished / 1000.0f).roundToInt()
                if (second != secondLeft) {
                    secondLeft = second
                }
                if (progressTime.toInt() >= 4 * secondLeft) {
                    if (GameProperties.warningSound && !warningSoundPlayed) {
                        warningSoundPlayed = true
                        playWarningBell()
                    }
                    changeTimerColor(R.color.game_red)
                }
                syncWithTimer(secondLeft)
            }
        }
        customCountDownTimer.onFinishListener = {
            if (_binding != null && isAdded) {
                changeTimerColor(R.color.game_green)
                syncWithTimer(0)
                if (navController.currentDestination?.id == R.id.soloGameFragment) {
                    navController.navigate(R.id.action_soloGameFragment_to_soloGameOverFragment)
                }
            }
        }
        binding.countTime.max = progressTime.toInt()
        binding.countTime.progress = progressTime.toInt()
        binding.timeCircleSolo.text = countDownTime.toString()
        changeTimerColor(R.color.game_green)
        customCountDownTimer.start()
    }

    private fun playWarningBell() {
        val ctx = context ?: return
        releaseMediaPlayer()
        mediaPlayer = MediaPlayer.create(ctx, R.raw.bell_sound)?.apply {
            setOnCompletionListener { mp ->
                mp.release()
                if (mediaPlayer === mp) {
                    mediaPlayer = null
                }
            }
            start()
        }
    }

    private fun updatePassUi() {
        binding.nextCountSolo.text = GameProperties.passCount.toString()
        if (GameProperties.passCount <= 0) {
            binding.nextSolo.visibility = GONE
            binding.nextSolo.isEnabled = false
        } else {
            customAnimations.growView(listOf(binding.nextSolo))
        }
    }

    private fun changeTimerColor(color: Int) {
        val ctx = context ?: return
        val resolved = ContextCompat.getColor(ctx, color)
        binding.countTime.setIndicatorColor(resolved)
        binding.timeCircleSolo.setTextColor(resolved)
    }

    private fun syncWithTimer(secondLeft: Int) {
        binding.countTime.progress = secondLeft
        binding.timeCircleSolo.text = secondLeft.toString()
    }

    private fun countWord(button: View, text: TextView) {
        button.setOnClickListener {
            if (isPausedByUser) return@setOnClickListener

            when (button.id) {
                R.id.cancel_solo -> {
                    cancelledWord++
                    text.text = cancelledWord.toString()
                    generateWords()
                }
                R.id.next_solo -> {
                    if (nextWord >= GameProperties.passCount) return@setOnClickListener
                    nextWord++
                    if (nextWord >= GameProperties.passCount) {
                        customAnimations.shrinkView(listOf(binding.nextSolo))
                    }
                    "${(GameProperties.passCount - nextWord).coerceAtLeast(0)}".also { text.text = it }
                    generateWords()
                }
                R.id.done_solo -> {
                    if (checkMainWord()) {
                        correctWord++
                        text.text = correctWord.toString()
                        generateWords()
                        customMainWord.changeEditTextsColor(R.drawable.bg_solo_word_correct)
                    } else {
                        customMainWord.changeEditTextsColor(R.drawable.bg_solo_word_wrong)
                        return@setOnClickListener
                    }
                }
            }
            customAnimations.slideWords(
                viewList = listOf(binding.wordCard)
            )
        }
    }

    private fun setupListeners() {
        binding.backSolo.setOnClickListener {
            quitWarning.showGameOverDialog("solo")
        }
        binding.pauseSolo.setOnClickListener {
            isPausedByUser = true
            customCountDownTimer.pauseTimer()
            binding.play.visibility = VISIBLE
            binding.pauseSolo.visibility = INVISIBLE
        }
        binding.play.setOnClickListener {
            isPausedByUser = false
            customCountDownTimer.resumeTimer()
            binding.play.visibility = INVISIBLE
            binding.pauseSolo.visibility = VISIBLE
        }
        binding.hint.setOnClickListener {
            if (!isPausedByUser) {
                currentWord?.let { customMainWord.giveHint(it.mainWord) }
            }
        }
    }

    private fun generateWords() {
        customMainWord.clearEditTexts(binding)
        if (sessionWordList.isEmpty()) {
            sessionWordList.addAll(sourceWordList.ifEmpty { Objects.defaultSoloWords })
        }
        val candidates = if (sessionWordList.size > 1 && currentWord != null) {
            sessionWordList.filter { it.mainWord != currentWord?.mainWord }
        } else {
            sessionWordList
        }
        val selected = candidates.random()
        currentWord = selected
        sessionWordList.remove(selected)

        customMainWord.flexibleTextViews(selected.mainWord, requireContext(), binding)
        binding.spoiler1.text = selected.spoilers.getOrElse(0) { "" }
        binding.spoiler2.text = selected.spoilers.getOrElse(1) { "" }
        binding.spoiler3.text = selected.spoilers.getOrElse(2) { "" }
        binding.spoiler4.text = selected.spoilers.getOrElse(3) { "" }
        binding.spoiler5.text = selected.spoilers.getOrElse(4) { "" }
        binding.spoiler6.text = selected.spoilers.getOrElse(5) { "" }
    }

    private fun normalizeWord(value: String): String {
        val azLocale = Locale("az")
        return value.trim()
            .lowercase(azLocale)
            .replace("\u0307", "")
    }

    private fun checkMainWord(): Boolean {
        val expected = currentWord?.mainWord ?: return false
        return normalizeWord(expected) == normalizeWord(customMainWord.getCombinedWord())
    }
}
