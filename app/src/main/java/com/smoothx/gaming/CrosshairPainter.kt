package com.smoothx.gaming

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.View
import kotlin.math.max

object CrosshairPainter {
    val styles = listOf("Dot", "Plus", "Plus + Dot", "Circle", "Circle + Dot", "T-Shape", "X-Cross")
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    fun draw(c: Canvas, cx: Float, cy: Float, cfg: CrosshairConfig, d: Float) {
        val alpha = (cfg.opacity * 255 / 100).coerceIn(0, 255)
        if (cfg.outline) pass(c, cx, cy, cfg, d, Color.BLACK, alpha, 2f * d)
        pass(c, cx, cy, cfg, d, cfg.color, alpha, 0f)
    }

    private fun pass(c: Canvas, cx: Float, cy: Float, cfg: CrosshairConfig, d: Float,
                     color: Int, alpha: Int, extra: Float) {
        val len = cfg.size * d
        val th = cfg.thickness * d + extra
        val gap = cfg.gap * d
        val e = extra / 2f
        paint.color = color
        paint.alpha = alpha
        when (cfg.style) {
            0 -> dot(c, cx, cy, cfg, d, e)
            1 -> plus(c, cx, cy, len, th, gap, e, false)
            2 -> { plus(c, cx, cy, len, th, gap, e, false); dot(c, cx, cy, cfg, d, e) }
            3 -> circle(c, cx, cy, len, th)
            4 -> { circle(c, cx, cy, len, th); dot(c, cx, cy, cfg, d, e) }
            5 -> plus(c, cx, cy, len, th, gap, e, true)
            6 -> {
                c.save(); c.rotate(45f, cx, cy)
                plus(c, cx, cy, len, th, gap, e, false)
                c.restore()
            }
        }
    }

    private fun dot(c: Canvas, cx: Float, cy: Float, cfg: CrosshairConfig, d: Float, e: Float) {
        paint.style = Paint.Style.FILL
        c.drawCircle(cx, cy, max(cfg.thickness * d * 1.2f, 1.5f * d) + e, paint)
    }

    private fun circle(c: Canvas, cx: Float, cy: Float, r: Float, th: Float) {
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = th
        c.drawCircle(cx, cy, r, paint)
        paint.style = Paint.Style.FILL
    }

    private fun plus(c: Canvas, cx: Float, cy: Float, len: Float, th: Float,
                     gap: Float, e: Float, omitTop: Boolean) {
        paint.style = Paint.Style.FILL
        val h = th / 2f
        val a = gap - e
        val b = gap + len + e
        c.drawRect(cx + a, cy - h, cx + b, cy + h, paint)   // kanan
        c.drawRect(cx - b, cy - h, cx - a, cy + h, paint)   // kiri
        c.drawRect(cx - h, cy + a, cx + h, cy + b, paint)   // bawah
        if (!omitTop) c.drawRect(cx - h, cy - b, cx + h, cy - a, paint) // atas
    }
}

class CrosshairView(context: Context) : View(context) {
    var cfg = CrosshairConfig()
        set(v) { field = v; invalidate() }

    override fun onDraw(canvas: Canvas) {
        CrosshairPainter.draw(canvas, width / 2f, height / 2f, cfg, resources.displayMetrics.density)
    }
}
