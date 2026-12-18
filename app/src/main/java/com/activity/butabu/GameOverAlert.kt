package com.activity.butabu

import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.LayoutInflater
import android.view.View.INVISIBLE
import androidx.navigation.NavController
import com.activity.butabu.databinding.AlertGameOverBinding
import com.activity.butabu.objects.GameProperties
import com.activity.butabu.objects.GameProperties.roundCurrent
import com.activity.butabu.objects.GameProperties.roundTotal
import com.activity.butabu.objects.Team1
import com.activity.butabu.objects.Team2
import com.activity.butabu.objects.WordCounts
import com.activity.butabu.objects.WordCounts.cancelledWord
import com.activity.butabu.objects.WordCounts.correctWord
import com.activity.butabu.objects.WordCounts.nextWord

class GameOverAlert(
    private val context: Context,
    private val customCountDownTimer: CustomCountDownTimer,
    private val navController: NavController,
    private val onNextRound: (() -> Unit)? = null
) {
    private var alertDialog: AlertDialog? = null

    fun showGameOverDialog() {
        val builder = AlertDialog.Builder(context)
        val view = AlertGameOverBinding.inflate(LayoutInflater.from(context))
        builder.setView(view.root)

        val isFinalTurn = roundCurrent >= roundTotal && Team1.played

        "Raund $roundCurrent/$roundTotal".also { view.round.text = it }
        if (isFinalTurn) {
            "Nəticələr".also { view.start.text = it }
            view.nextTeam.visibility = INVISIBLE
        }

        if (!Team1.played) {
            view.teamCurrent.text = Team1.name
            "Növbəti: ${Team2.name}".also { view.nextTeam.text = it }
            Team1.totalNext += nextWord
            Team2.played = false
            Team1.played = true
        } else {
            view.teamCurrent.text = Team2.name
            "Növbəti: ${Team1.name}".also { view.nextTeam.text = it }
            Team2.totalNext += nextWord
            Team1.played = false
            Team2.played = true
            roundCurrent++
        }

        view.cancelCount.text = cancelledWord.toString()
        view.nextCount.text = nextWord.toString()
        view.doneCount.text = correctWord.toString()

        view.geri.setOnClickListener {
            alertDialog?.dismiss()
            WordCounts.reset()
            Team1.reset()
            Team2.reset()
            GameProperties.reset()
            navController.popBackStack()
        }
        view.start.setOnClickListener {
            alertDialog?.dismiss()
            if (roundCurrent > roundTotal) {
                navController.navigate(R.id.action_gameFragment_to_gameOverFragment)
            } else {
                onNextRound?.invoke()
                customCountDownTimer.restart()
            }
        }

        alertDialog = builder.create()
        alertDialog?.setCancelable(false)
        alertDialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        alertDialog?.show()
    }

    fun dismiss() {
        alertDialog?.dismiss()
        alertDialog = null
    }
}
