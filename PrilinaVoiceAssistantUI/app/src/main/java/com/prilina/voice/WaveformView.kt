package com.prilina.voice

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import android.animation.ValueAnimator
import android.view.animation.LinearInterpolator
import kotlin.math.abs
import kotlin.math.sin

class WaveformView @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : View(context, attrs) {
    enum class Mode { IDLE, LISTENING, THINKING, SPEAKING }
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var phase = 0f
    private var level = 0.25f
    private var mode = Mode.IDLE
    private val animator = ValueAnimator.ofFloat(0f, 1f).apply {
        duration = 1100; repeatCount = ValueAnimator.INFINITE; interpolator = LinearInterpolator()
        addUpdateListener { phase = it.animatedValue as Float * (Math.PI.toFloat() * 2f); invalidate() }
    }
    fun setMode(next: Mode) {
        mode = next
        if (next == Mode.IDLE) { if (animator.isStarted) animator.pause() }
        else if (!animator.isStarted) animator.start() else animator.resume()
        invalidate()
    }
    fun setLevel(db: Float) { level = (0.18f + (db + 2f) / 14f).coerceIn(0.18f, 1f); invalidate() }
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val bars = 31; val gap = width / 48f; val barW = gap * 0.55f
        for (i in 0 until bars) {
            val x = width / 2f + (i - (bars - 1) / 2f) * gap
            val wave = abs(sin(i * 0.48f + phase))
            val h = when (mode) {
                Mode.IDLE -> 4f + wave * 5f
                Mode.LISTENING -> 5f + wave * (height * 0.43f) * level
                Mode.THINKING -> 7f + abs(sin(i * 0.23f - phase * 1.6f)) * height * 0.34f
                Mode.SPEAKING -> 6f + wave * height * 0.42f
            }
            paint.color = if (i < bars / 2) 0xFF55E9EF.toInt() else 0xFF9B79FF.toInt()
            paint.alpha = 190 + (wave * 65).toInt()
            canvas.drawRoundRect(RectF(x - barW/2, height/2f-h/2f, x+barW/2, height/2f+h/2f), barW, barW, paint)
        }
    }
}
