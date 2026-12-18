package com.smoothx.gaming

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.ServiceInfo
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.Icon
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.view.WindowManager.LayoutParams.*
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.app.ServiceCompat

class OverlayService : Service() {

    companion object {
        const val ACTION_STOP = "com.smoothx.gaming.STOP"
        private const val CH_ID = "smoothx_overlay"
        @Volatile var isRunning = false
    }

    private var wm: WindowManager? = null
    private var panel: LinearLayout? = null
    private var panelParams: WindowManager.LayoutParams? = null
    private var crossView: CrosshairView? = null
    private var crossParams: WindowManager.LayoutParams? = null
    private var fpsText: TextView? = null
    private var infoText: TextView? = null
    private var sensiText: TextView? = null
    private var fpsMeter: FpsMeter? = null

    private val prefListener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ -> applyConfig() }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) { stopSelf(); return START_NOT_STICKY }
        startAsForeground()
        if (!Settings.canDrawOverlays(this)) { stopSelf(); return START_NOT_STICKY }
        if (panel == null) buildOverlay()
        isRunning = true
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        isRunning = false
        fpsMeter?.stop()
        Prefs.sp(this).unregisterOnSharedPreferenceChangeListener(prefListener)
        try { panel?.let { wm?.removeView(it) } } catch (_: Exception) {}
        try { crossView?.let { wm?.removeView(it) } } catch (_: Exception) {}
        panel = null; crossView = null
        super.onDestroy()
    }

    private fun startAsForeground() {
        val nm = getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= 26) {
            nm.createNotificationChannel(
                NotificationChannel(CH_ID, "SmoothX Overlay", NotificationManager.IMPORTANCE_LOW))
        }
        val stopPi = PendingIntent.getService(this, 0,
            Intent(this, OverlayService::class.java).setAction(ACTION_STOP), PendingIntent.FLAG_IMMUTABLE)
        val openPi = PendingIntent.getActivity(this, 1,
            Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
        val n = Notification.Builder(this, CH_ID)
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .setContentTitle("SmoothX aktif")
            .setContentText("Overlay FPS & crosshair berjalan")
            .setContentIntent(openPi)
            .addAction(Notification.Action.Builder(
                Icon.createWithResource(this, android.R.drawable.ic_menu_close_clear_cancel),
                "Stop", stopPi).build())
            .setOngoing(true)
            .build()
        ServiceCompat.startForeground(this, 1, n,
            if (Build.VERSION.SDK_INT >= 34) ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE else 0)
    }

    private fun buildOverlay() {
        val wm = getSystemService(WINDOW_SERVICE) as WindowManager
        this.wm = wm
        val d = resources.displayMetrics.density
        fun dp(v: Int) = (v * d).toInt()

        // ---- Crosshair (tembus sentuh) ----
        val cv = CrosshairView(this)
        val cp = WindowManager.LayoutParams(dp(220), dp(220), TYPE_APPLICATION_OVERLAY,
            FLAG_NOT_FOCUSABLE or FLAG_NOT_TOUCHABLE or FLAG_LAYOUT_IN_SCREEN or FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT).apply { gravity = Gravity.CENTER }
        wm.addView(cv, cp)
        crossView = cv; crossParams = cp

        // ---- Panel mengambang ----
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(8), dp(12), dp(10))
            background = GradientDrawable().apply {
                setColor(0xE6101A2A.toInt()); cornerRadius = dp(16).toFloat(); setStroke(dp(1), 0x6635D9FF)
            }
        }
        fun label(text: String, size: Float, color: Int, bold: Boolean = false) = TextView(this).apply {
            this.text = text; textSize = size; setTextColor(color)
            if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
        }
        val cyan = 0xFF35D9FF.toInt()
        val muted = 0xFF91A2B8.toInt()

        root.addView(label("SMOOTHX  ⠿", 9f, muted))
        val fps = label("--", 26f, cyan, true)
        root.addView(fps)
        root.addView(label("DISPLAY FPS", 8f, muted))
        val info = label("-- ms terlambat", 10f, Color.WHITE)
        root.addView(info)
        val sensi = label("", 10f, Color.WHITE).apply { visibility = View.GONE; setPadding(0, dp(6), 0, 0) }
        root.addView(sensi)

        fun btn(text: String, onClick: () -> Unit) = TextView(this).apply {
            this.text = text; textSize = 14f; setTextColor(Color.WHITE); gravity = Gravity.CENTER
            setPadding(dp(12), dp(6), dp(12), dp(6))
            background = GradientDrawable().apply { setColor(0xFF26384B.toInt()); cornerRadius = dp(10).toFloat() }
            setOnClickListener { onClick() }
            layoutParams = LinearLayout.LayoutParams(-2, -2).apply { marginEnd = dp(6) }
        }
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; setPadding(0, dp(8), 0, 0) }
        row.addView(btn("✛") {
            val c = CrosshairConfig.load(this); c.copy(enabled = !c.enabled).save(this)
        })
        row.addView(btn("S") {
            sensi.visibility = if (sensi.visibility == View.GONE) View.VISIBLE else View.GONE
        })
        row.addView(btn("✕") { stopSelf() })
        root.addView(row)

        val pp = WindowManager.LayoutParams(-2, -2, TYPE_APPLICATION_OVERLAY,
            FLAG_NOT_FOCUSABLE or FLAG_LAYOUT_NO_LIMITS, PixelFormat.TRANSLUCENT).apply {
            gravity = Gravity.TOP or Gravity.START; x = dp(16); y = dp(60)
        }
        var sx = 0; var sy = 0; var tx = 0f; var ty = 0f
        root.setOnTouchListener { _, e ->
            when (e.action) {
                MotionEvent.ACTION_DOWN -> { sx = pp.x; sy = pp.y; tx = e.rawX; ty = e.rawY }
                MotionEvent.ACTION_MOVE -> {
                    pp.x = sx + (e.rawX - tx).toInt(); pp.y = sy + (e.rawY - ty).toInt()
                    wm.updateViewLayout(root, pp)
                }
            }
            true
        }
        wm.addView(root, pp)
        panel = root; panelParams = pp
        fpsText = fps; infoText = info; sensiText = sensi

        fpsMeter = FpsMeter { f, worstMs ->
            fpsText?.text = f.toString()
            infoText?.text = "frame terlama ${worstMs.toInt()} ms"
        }.also { it.start() }

        Prefs.sp(this).registerOnSharedPreferenceChangeListener(prefListener)
        applyConfig()
    }

    private fun applyConfig() {
        val cfg = CrosshairConfig.load(this)
        val d = resources.displayMetrics.density
        crossView?.let { v ->
            v.cfg = cfg
            v.visibility = if (cfg.enabled) View.VISIBLE else View.GONE
            crossParams?.let { p ->
                p.x = (cfg.offsetX * d).toInt(); p.y = (cfg.offsetY * d).toInt()
                try { wm?.updateViewLayout(v, p) } catch (_: Exception) {}
            }
        }
        sensiText?.text = SENSI_LABELS.zip(SensiStore.load(this))
            .joinToString("\n") { "${it.first}: ${it.second}" }
    }
}
