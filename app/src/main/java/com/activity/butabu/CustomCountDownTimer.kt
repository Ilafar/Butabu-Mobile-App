package com.activity.butabu

import android.os.CountDownTimer

class CustomCountDownTimer(
    private var millisInFuture: Long,
    private var countDownInterval: Long
) {
    private var millisUntilFinished: Long = millisInFuture
    private var internalTimer: InternalTimer? = null
    private var isRunning: Boolean = false

    var onTickListener: ((millisUntilFinished: Long) -> Unit)? = null
    var onFinishListener: (() -> Unit)? = null

    private class InternalTimer(
        private val parent: CustomCountDownTimer,
        millisInFuture: Long,
        countDownInterval: Long
    ) : CountDownTimer(millisInFuture, countDownInterval) {

        override fun onTick(millisUntilFinished: Long) {
            parent.millisUntilFinished = millisUntilFinished
            parent.onTickListener?.invoke(millisUntilFinished)
        }

        override fun onFinish() {
            parent.millisUntilFinished = 0L
            parent.isRunning = false
            parent.onFinishListener?.invoke()
        }
    }

    fun pauseTimer() {
        internalTimer?.cancel()
        internalTimer = null
        isRunning = false
    }

    fun resumeTimer() {
        if (!isRunning && millisUntilFinished > 0L) {
            internalTimer = InternalTimer(this, millisUntilFinished, countDownInterval)
            isRunning = true
            internalTimer?.start()
        }
    }

    fun start() {
        if (isRunning) return
        millisUntilFinished = millisInFuture
        internalTimer?.cancel()
        internalTimer = InternalTimer(this, millisInFuture, countDownInterval)
        isRunning = true
        internalTimer?.start()
    }

    fun restart() {
        internalTimer?.cancel()
        internalTimer = null
        isRunning = false
        millisUntilFinished = millisInFuture
        start()
    }

    fun destroy() {
        internalTimer?.cancel()
        internalTimer = null
        isRunning = false
    }
}
