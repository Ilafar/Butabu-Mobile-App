package com.activity.butabu

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ObjectAnimator
import android.view.View
import android.view.animation.Animation
import android.view.animation.ScaleAnimation

class CustomAnimations : Animation() {

    fun shrinkView(viewList: List<View>) {
        viewList.forEach { view ->
            val shrinkAnimation = ScaleAnimation(
                1f, 0f,
                1f, 0f,
                RELATIVE_TO_SELF, 0.9f,
                RELATIVE_TO_SELF, 0.5f
            ).apply {
                duration = 200
                fillAfter = false
                setAnimationListener(object : AnimationListener {
                    override fun onAnimationStart(animation: Animation?) {
                        view.isEnabled = false
                    }

                    override fun onAnimationEnd(animation: Animation?) {
                        view.visibility = View.GONE
                    }

                    override fun onAnimationRepeat(animation: Animation?) {}
                })
            }
            view.startAnimation(shrinkAnimation)
        }
    }

    fun growView(viewList: List<View>) {
        viewList.forEach { view ->
            view.clearAnimation()
            view.scaleX = 1f
            view.scaleY = 1f
            view.visibility = View.VISIBLE
            view.isEnabled = true
        }
    }

    fun slideWords(
        leftFrom: Float = 0f,
        leftTo: Float = -1000f,
        rightFrom: Float = 1000f,
        rightTo: Float = 0f,
        viewList: List<View>
    ) {
        viewList.forEach { view ->
            val firstAnimator = ObjectAnimator.ofFloat(view, "translationX", leftFrom, leftTo).apply {
                duration = 200
            }
            val secondAnimator = ObjectAnimator.ofFloat(view, "translationX", rightFrom, rightTo).apply {
                duration = 200
            }
            firstAnimator.addListener(
                object : AnimatorListenerAdapter() {
                    override fun onAnimationEnd(animation: Animator) {
                        secondAnimator.start()
                    }
                }
            )
            firstAnimator.start()
        }
    }
}
