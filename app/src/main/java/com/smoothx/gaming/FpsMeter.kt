package com.smoothx.gaming

import android.view.Choreographer
import kotlin.math.roundToInt

/** Mengukur frame rate tampilan (vsync) + frame terlambat. Bukan FPS internal game. */
class FpsMeter(private val onUpdate: (fps: Int, worstMs: Float) -> Unit) : Choreographer.FrameCallback {
    private var running = false
    private var last = 0L
    private var windowStart = 0L
    private var frames = 0
    private var worst = 0L

    fun start() {
        if (running) return
        running = true; last = 0L; frames = 0; worst = 0L
        Choreographer.getInstance().postFrameCallback(this)
    }

    fun stop() {
        running = false
        Choreographer.getInstance().removeFrameCallback(this)
    }

    override fun doFrame(t: Long) {
        if (!running) return
        if (last == 0L) windowStart = t else {
            frames++
            val dt = t - last
            if (dt > worst) worst = dt
        }
        last = t
        val elapsed = t - windowStart
        if (elapsed >= 1_000_000_000L) {
            onUpdate((frames * 1e9 / elapsed).roundToInt(), worst / 1e6f)
            frames = 0; worst = 0L; windowStart = t
        }
        Choreographer.getInstance().postFrameCallback(this)
    }
}
