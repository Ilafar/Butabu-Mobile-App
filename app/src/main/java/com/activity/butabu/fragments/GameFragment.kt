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
import com.activity.butabu.GameOverAlert
import com.activity.butabu.QuitWarning
import com.activity.butabu.R
import com.activity.butabu.databinding.FragmentGameBinding
import com.activity.butabu.dataclasses.Words
import com.activity.butabu.objects.FireStoreRepository
import com.activity.butabu.objects.GameProperties
import com.activity.butabu.objects.Objects
import com.activity.butabu.objects.Team1
import com.activity.butabu.objects.Team2
import com.activity.butabu.objects.WordCounts
import com.activity.butabu.objects.WordCounts.cancelledWord
import com.activity.butabu.objects.WordCounts.correctWord
import com.activity.butabu.objects.WordCounts.nextWord
import kotlin.math.roundToInt

class GameFragment : Fragment() {
    private val navController by lazy { findNavController() }

    private var _binding: FragmentGameBinding? = null
    private val binding get() = _binding!!

    private lateinit var customAlertDialog: GameOverAlert
    private lateinit var quitWarning: QuitWarning
    private lateinit var customCountDownTimer: CustomCountDownTimer
    private val customAnimations = CustomAnimations()

    private var sourceWordList: List<Words> = emptyList()
    private val sessionWordList = ArrayList<Words>()
    private val usedWordList = ArrayList<Words>()

    private var countDownTime = 60
    private var clockTime = 60_000L
    private var progressTime = 60f
    private var secondLeft = 0
    private var warningSoundPlayed = false
    private var isPausedByUser = false
    private var mediaPlayer: MediaPlayer? = null

    private lateinit var onBackPressCallback: OnBackPressedCallback

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentGameBinding.inflate(inflater, container, false)
        val context = requireContext()

        GameProperties.loadSettings(context)
        countDownTime = GameProperties.time
        clockTime = (countDownTime * 1000).toLong()
        progressTime = (clockTime / 1000).toFloat()
        secondLeft = countDownTime
        warningSoundPlayed = false
        isPausedByUser = false

        sourceWordList = if (FireStoreRepository.wordList.isNotEmpty()) {
            ArrayList(FireStoreRepository.wordList)
        } else {
            ArrayList(Objects.defaultMainWords)
        }
        sessionWordList.clear()
        sessionWordList.addAll(sourceWordList)
        usedWordList.clear()

        customCountDownTimer = CustomCountDownTimer(clockTime, 1000)
        quitWarning = QuitWarning(
            context = context,
            customCountDownTimer = customCountDownTimer,
            navController = navController,
            gameFragmentBinding = binding,
            onResumeCallback = {
                isPausedByUser = false
                _binding?.apply {
                    play.visibility = GONE
                    pause.visibility = VISIBLE
                }
            }
        )
        customAlertDialog = GameOverAlert(
            context = context,
            customCountDownTimer = customCountDownTimer,
            navController = navController,
            onNextRound = {
                warningSoundPlayed = false
                isPausedByUser = false
                _binding?.apply {
                    play.visibility = GONE
                    pause.visibility = VISIBLE
                }
                updateScoreboardHeader()
                generateWords("next")
            }
        )

        resetTotalValues()
        updateScoreboardHeader()
        updatePassUiForNewRound()
        generateWords("next")
        setListeners()
        setTimer()
        countWord(binding.cancel, binding.cancelCount)
        countWord(binding.next, binding.nextCount)
        countWord(binding.done, binding.doneCount)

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
        customAlertDialog.dismiss()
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

    private fun updateScoreboardHeader() {
        val ctx = context ?: return
        binding.team1Label.text = Team1.name
        binding.team2Label.text = Team2.name
        binding.roundBadge.text = "${GameProperties.roundCurrent.coerceAtMost(GameProperties.roundTotal)}/${GameProperties.roundTotal}"

        val activeStrokePx = (2 * resources.displayMetrics.density).toInt()
        val inactiveStrokePx = (1 * resources.displayMetrics.density).toInt()
        val outlineColor = ContextCompat.getColor(ctx, R.color.md_theme_outlineVariant)
        val greenColor = ContextCompat.getColor(ctx, R.color.game_green)
        val primaryColor = ContextCompat.getColor(ctx, R.color.md_theme_primary)

        if (!Team1.played) {
            binding.team1Card.strokeColor = greenColor
            binding.team1Card.strokeWidth = activeStrokePx
            binding.team2Card.strokeColor = outlineColor
            binding.team2Card.strokeWidth = inactiveStrokePx
        } else {
            binding.team1Card.strokeColor = outlineColor
            binding.team1Card.strokeWidth = inactiveStrokePx
            binding.team2Card.strokeColor = primaryColor
            binding.team2Card.strokeWidth = activeStrokePx
        }
    }

    private fun onBackPressedCustom() {
        onBackPressCallback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                quitWarning.showGameOverDialog("team")
            }
        }
        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner, onBackPressCallback
        )
    }

    private fun setTimer() {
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
                customAlertDialog.showGameOverDialog()
                changeTimerColor(R.color.game_green)
                syncWithTimer(0)
                resetRoundValues()
            }
        }
        binding.countTime.max = progressTime.toInt()
        binding.countTime.progress = progressTime.toInt()
        binding.timeCircle.text = countDownTime.toString()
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

    private fun updatePassUiForNewRound() {
        binding.nextCount.text = GameProperties.passCount.toString()
        if (GameProperties.passCount <= 0) {
            binding.next.visibility = GONE
            binding.next.isEnabled = false
        } else {
            customAnimations.growView(listOf(binding.next))
        }
    }

    private fun resetRoundValues() {
        WordCounts.reset()
        warningSoundPlayed = false
        binding.cancelCount.text = cancelledWord.toString()
        binding.doneCount.text = correctWord.toString()
        updatePassUiForNewRound()
    }

    private fun resetTotalValues() {
        WordCounts.reset()
        Team1.reset()
        Team2.reset()
        GameProperties.reset()
        binding.team1.text = "0"
        binding.team2.text = "0"
        binding.cancelCount.text = "0"
        binding.doneCount.text = "0"
    }

    private fun setListeners() {
        binding.apply {
            backBack.setOnClickListener {
                quitWarning.showGameOverDialog("team")
            }
            pause.setOnClickListener {
                isPausedByUser = true
                customCountDownTimer.pauseTimer()
                play.visibility = VISIBLE
                pause.visibility = INVISIBLE
            }
            play.setOnClickListener {
                isPausedByUser = false
                customCountDownTimer.resumeTimer()
                play.visibility = GONE
                pause.visibility = VISIBLE
            }
            returnLastWord.setOnClickListener {
                if (!isPausedByUser && usedWordList.size > 1) {
                    generateWords("back")
                    customAnimations.slideWords(
                        0f,
                        1000f,
                        -1000f,
                        0f,
                        listOf(binding.wordCard)
                    )
                }
            }
        }
    }

    private fun changeTimerColor(color: Int) {
        val ctx = context ?: return
        val resolved = ContextCompat.getColor(ctx, color)
        binding.countTime.setIndicatorColor(resolved)
        binding.timeCircle.setTextColor(resolved)
    }

    private fun syncWithTimer(secondLeft: Int) {
        binding.countTime.progress = secondLeft
        binding.timeCircle.text = secondLeft.toString()
    }

    private fun countWord(button: View, text: TextView) {
        button.setOnClickListener {
            if (isPausedByUser) return@setOnClickListener

            when (button.id) {
                R.id.cancel -> {
                    if (!Team1.played) {
                        Team1.totalCancelled++
                    } else {
                        Team2.totalCancelled++
                    }
                    cancelledWord++
                    text.text = cancelledWord.toString()
                }
                R.id.next -> {
                    if (nextWord >= GameProperties.passCount) return@setOnClickListener
                    nextWord++
                    if (nextWord >= GameProperties.passCount) {
                        customAnimations.shrinkView(listOf(binding.next))
                    }
                    "${(GameProperties.passCount - nextWord).coerceAtLeast(0)}".also { text.text = it }
                }
                R.id.done -> {
                    if (!Team1.played) {
                        Team1.totalCorrect++
                        binding.team1.text = Team1.totalCorrect.toString()
                    } else {
                        Team2.totalCorrect++
                        binding.team2.text = Team2.totalCorrect.toString()
                    }
                    correctWord++
                    text.text = correctWord.toString()
                }
            }

            generateWords("next")
            customAnimations.slideWords(
                0f,
                -1000f,
                1000f,
                0f,
                listOf(binding.wordCard)
            )
        }
    }

    private fun generateWords(direction: String) {
        val word: Words
        if (direction == "back" && usedWordList.size > 1) {
            val current = usedWordList.removeLast()
            sessionWordList.add(current)
            word = usedWordList.last()
        } else {
            if (sessionWordList.isEmpty()) {
                sessionWordList.addAll(sourceWordList.ifEmpty { Objects.defaultMainWords })
            }
            val lastShown = usedWordList.lastOrNull()
            val candidates = if (sessionWordList.size > 1 && lastShown != null) {
                sessionWordList.filter { it.mainWord != lastShown.mainWord }
            } else {
                sessionWordList
            }
            word = candidates.random()
            sessionWordList.remove(word)
            usedWordList.add(word)
        }

        binding.mainWord.text = word.mainWord
        binding.prohibited1.text = word.prohibitedWords.getOrElse(0) { "" }
        binding.prohibited2.text = word.prohibitedWords.getOrElse(1) { "" }
        binding.prohibited3.text = word.prohibitedWords.getOrElse(2) { "" }
        binding.prohibited4.text = word.prohibitedWords.getOrElse(3) { "" }
    }
}
