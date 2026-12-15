package com.activity.butabu

import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.navigation.fragment.NavHostFragment
import com.activity.butabu.fragments.CategoryFragment
import com.activity.butabu.fragments.DifficultyFragment
import com.activity.butabu.fragments.InfoFragment
import com.activity.butabu.fragments.MenuFragment

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val navHost = supportFragmentManager.findFragmentById(R.id.fragmentContainerView) as? NavHostFragment
        navHost?.childFragmentManager?.registerFragmentLifecycleCallbacks(
            object : FragmentManager.FragmentLifecycleCallbacks() {
                override fun onFragmentViewCreated(
                    fm: FragmentManager,
                    f: Fragment,
                    v: View,
                    savedInstanceState: Bundle?
                ) {
                    applyEdgeToEdgeInsets(v)
                    updateSystemBarAppearance(f)
                }

                override fun onFragmentResumed(fm: FragmentManager, f: Fragment) {
                    updateSystemBarAppearance(f)
                }
            },
            false
        )
    }

    private fun applyEdgeToEdgeInsets(view: View) {
        val baseLeft = view.paddingLeft
        val baseTop = view.paddingTop
        val baseRight = view.paddingRight
        val baseBottom = view.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(view) { v, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            )
            v.setPadding(
                baseLeft + bars.left,
                baseTop + bars.top,
                baseRight + bars.right,
                baseBottom + bars.bottom
            )
            insets
        }
        ViewCompat.requestApplyInsets(view)
    }

    private fun updateSystemBarAppearance(fragment: Fragment) {
        val isDarkHeroScreen = fragment is MenuFragment ||
            fragment is DifficultyFragment ||
            fragment is CategoryFragment ||
            fragment is InfoFragment

        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.isAppearanceLightStatusBars = !isDarkHeroScreen
        controller.isAppearanceLightNavigationBars = !isDarkHeroScreen
    }
}
