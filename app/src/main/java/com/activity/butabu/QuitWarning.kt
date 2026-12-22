package com.activity.butabu

import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.LayoutInflater
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import com.activity.butabu.databinding.AlertQuitWarningBinding
import com.activity.butabu.databinding.FragmentGameBinding
import com.activity.butabu.databinding.FragmentSoloGameBinding
import com.activity.butabu.objects.GameProperties
import com.activity.butabu.objects.Team1
import com.activity.butabu.objects.Team2
import com.activity.butabu.objects.WordCounts

class QuitWarning(
    private val context: Context,
    private val customCountDownTimer: CustomCountDownTimer,
    private val navController: NavController,
    private val gameFragmentBinding: FragmentGameBinding? = null,
    private val soloGameBinding: FragmentSoloGameBinding? = null,
    private val onResumeCallback: (() -> Unit)? = null
) {

    private var alertDialog: AlertDialog? = null

    fun showGameOverDialog(fragment: String) {
        if (alertDialog?.isShowing == true) return

        val builder = AlertDialog.Builder(context)
        val view = AlertQuitWarningBinding.inflate(LayoutInflater.from(context))
        builder.setView(view.root)

        customCountDownTimer.pauseTimer()
        view.no.setOnClickListener {
            alertDialog?.dismiss()
            onResumeCallback?.invoke()
            customCountDownTimer.resumeTimer()
        }
        view.yes.setOnClickListener {
            alertDialog?.dismiss()
            customCountDownTimer.destroy()
            resetValues()
            changeTimerColor(R.color.game_green, fragment)
            navController.popBackStack()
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

    private fun resetValues() {
        WordCounts.reset()
        Team1.reset()
        Team2.reset()
        GameProperties.reset()
    }

    private fun changeTimerColor(color: Int, fragment: String) {
        val resolvedColor = ContextCompat.getColor(context, color)
        if (fragment == "solo") {
            soloGameBinding?.countTime?.setIndicatorColor(resolvedColor)
            soloGameBinding?.timeCircleSolo?.setTextColor(resolvedColor)
        } else {
            gameFragmentBinding?.countTime?.setIndicatorColor(resolvedColor)
            gameFragmentBinding?.timeCircle?.setTextColor(resolvedColor)
        }
    }
}
