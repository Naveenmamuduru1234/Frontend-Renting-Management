package com.simats.equipmentrental

import android.animation.ValueAnimator
import android.content.Intent
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.core.animation.doOnEnd

class TermsConditionsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_terms_conditions)

        val btnAccept = findViewById<Button>(R.id.btnAccept)
        val headerLayout = findViewById<LinearLayout>(R.id.headerLayout)

        val gradientColors = arrayOf(
            intArrayOf(0xFF00A63E.toInt(), 0xFF155DFC.toInt()),
            intArrayOf(0xFF0BAF2A.toInt(), 0xFF4A90E2.toInt()),
            intArrayOf(0xFF00C853.toInt(), 0xFF2979FF.toInt())
        )

        var currentIndex = 0

        fun animateGradient() {
            val startColors = gradientColors[currentIndex % gradientColors.size]
            val endColors = gradientColors[(currentIndex + 1) % gradientColors.size]

            val gradientDrawable = GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                startColors
            )
            headerLayout.background = gradientDrawable

            val animator = ValueAnimator.ofFloat(0f, 1f)
            animator.duration = 5000
            animator.addUpdateListener { valueAnimator ->
                val fraction = valueAnimator.animatedFraction
                val newColors = IntArray(2) { i ->
                    blendColors(startColors[i], endColors[i], fraction) // ✅ works now
                }
                gradientDrawable.colors = newColors
            }
            animator.doOnEnd {
                currentIndex++
                animateGradient()
            }
            animator.start()
        }

        animateGradient()

        btnAccept.setOnClickListener {
            startActivity(Intent(this, HomeActivity::class.java))
            finish()
        }
    }

    // Move this **outside onCreate**
    private fun blendColors(from: Int, to: Int, fraction: Float): Int {
        val inverse = 1 - fraction
        val a = ((from shr 24 and 0xff) * inverse + (to shr 24 and 0xff) * fraction).toInt()
        val r = ((from shr 16 and 0xff) * inverse + (to shr 16 and 0xff) * fraction).toInt()
        val g = ((from shr 8 and 0xff) * inverse + (to shr 8 and 0xff) * fraction).toInt()
        val b = ((from and 0xff) * inverse + (to and 0xff) * fraction).toInt()
        return a shl 24 or (r shl 16) or (g shl 8) or b
    }
}
