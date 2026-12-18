package com.smoothx.gaming

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.display.DisplayManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Display
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

private val Bg = Color(0xFF080D17)
private val Panel = Color(0xFF121C2B)
private val Cyan = Color(0xFF35D9FF)
private val Muted = Color(0xFF91A2B8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent { SmoothXApp() }
    }
}

@Composable
fun SmoothXApp() {
    var tab by remember { mutableIntStateOf(0) }
    val items = listOf(
        "Home" to Icons.Default.Home, "Crosshair" to Icons.Default.GpsFixed,
        "Sensi" to Icons.Default.Tune, "Device" to Icons.Default.Info
    )
    MaterialTheme(colorScheme = darkColorScheme(
        background = Bg, surface = Panel, primary = Cyan,
        onBackground = Color.White, onSurface = Color.White)) {
        Scaffold(
            containerColor = Bg,
            bottomBar = {
                NavigationBar(containerColor = Color(0xFF0D1522)) {
                    items.forEachIndexed { i, (label, icon) ->
                        NavigationBarItem(
                            selected = tab == i, onClick = { tab = i },
                            icon = { Icon(icon, null) },
                            label = { Text(label, fontSize = 11.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Bg, selectedTextColor = Cyan, indicatorColor = Cyan,
                                unselectedIconColor = Muted, unselectedTextColor = Muted)
                        )
                    }
                }
            }
        ) { pad ->
            Column(
                Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Header()
                when (tab) {
                    0 -> HomeScreen()
                    1 -> CrosshairScreen()
                    2 -> SensiScreen()
                    else -> DeviceScreen()
                }
            }
        }
    }
}

// ───────────────────────── HOME ─────────────────────────

@Composable
fun HomeScreen() {
    val ctx = LocalContext.current
    var running by remember { mutableStateOf(OverlayService.isRunning) }
    var gameFound by remember { mutableStateOf(findGame(ctx) != null) }
    var overlayOk by remember { mutableStateOf(Settings.canDrawOverlays(ctx)) }
    var crossOn by remember { mutableStateOf(CrosshairConfig.load(ctx).enabled) }

    LaunchedEffect(Unit) {
        while (true) {
            running = OverlayService.isRunning
            gameFound = findGame(ctx) != null
            overlayOk = Settings.canDrawOverlays(ctx)
            crossOn = CrosshairConfig.load(ctx).enabled
            delay(800)
        }
    }
    val notif = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(
                ctx, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED)
            notif.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF172C43), Color(0xFF101A2A), Color(0xFF0F3340))))
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("YOUR GAME,\nFEEL SMOOTHER.", fontSize = 26.sp, lineHeight = 31.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(4.dp))
                Text(if (running) "Overlay aktif di atas game" else "Buka Free Fire + overlay FPS & crosshair",
                    color = Muted, fontSize = 12.sp)
            }
            Icon(Icons.Default.Speed, null, tint = Cyan, modifier = Modifier.size(54.dp))
        }
        Button(
            onClick = {
                if (running) {
                    ctx.startService(Intent(ctx, OverlayService::class.java).setAction(OverlayService.ACTION_STOP))
                    running = false
                } else if (startSession(ctx)) running = true
            },
            modifier = Modifier.fillMaxWidth().height(60.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = if (running) Color(0xFF3A1F2A) else Cyan)
        ) {
            Icon(if (running) Icons.Default.Stop else Icons.Default.PlayArrow, null,
                tint = if (running) Color(0xFFFF6B6B) else Bg, modifier = Modifier.size(28.dp))
            Spacer(Modifier.width(8.dp))
            Text(if (running) "STOP" else "START", fontSize = 18.sp, fontWeight = FontWeight.Black,
                color = if (running) Color(0xFFFF6B6B) else Bg, letterSpacing = 2.sp)
        }
    }

    SectionTitle("STATUS", "Pastikan semuanya siap sebelum START")
    InfoRow("Izin overlay", if (overlayOk) "Aktif ✓" else "Belum (tekan START untuk mengaktifkan)")
    InfoRow("Free Fire", if (gameFound) "Terdeteksi ✓" else "Belum terpasang")
    InfoRow("Crosshair", if (crossOn) "ON" else "OFF")

    Text("FPS di jendela mengambang adalah frame rate tampilan (Display FPS) + frame terlama. " +
            "Android tidak mengizinkan aplikasi biasa membaca FPS internal game lain. " +
            "Gunakan tombol ✛ untuk crosshair, S untuk nilai sensi, ✕ untuk berhenti.",
        color = Muted, fontSize = 11.sp)
}

fun startSession(ctx: Context): Boolean {
    if (!Settings.canDrawOverlays(ctx)) {
        Toast.makeText(ctx, "Aktifkan izin \"Tampil di atas aplikasi lain\" lalu tekan START lagi",
            Toast.LENGTH_LONG).show()
        ctx.startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:${ctx.packageName}")))
        return false
    }
    val game = findGame(ctx)
    if (game == null) {
        ctx.startActivity(Intent(Intent.ACTION_VIEW,
            Uri.parse("https://play.google.com/store/apps/details?id=com.dts.freefireth")))
        return false
    }
    ContextCompat.startForegroundService(ctx, Intent(ctx, OverlayService::class.java))
    ctx.startActivity(game)
    return true
}

// ───────────────────────── CROSSHAIR ─────────────────────────

@Composable
fun CrosshairScreen() {
    val ctx = LocalContext.current
    var cfg by remember { mutableStateOf(CrosshairConfig.load(ctx)) }
    var hue by remember { mutableFloatStateOf(190f) }
    fun upd(n: CrosshairConfig) { cfg = n; n.save(ctx) }

    SectionTitle("CROSSHAIR", "Perubahan langsung tampil di overlay game")
    CrosshairPreview(cfg)

    PanelCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Tampilkan crosshair", Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
            Switch(cfg.enabled, { upd(cfg.copy(enabled = it)) })
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Outline hitam", Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
            Switch(cfg.outline, { upd(cfg.copy(outline = it)) })
        }
    }

    PanelCard {
        Text("Style", color = Muted, fontSize = 12.sp)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CrosshairPainter.styles.forEachIndexed { i, name ->
                Chip(name, cfg.style == i) { upd(cfg.copy(style = i)) }
            }
        }
        Text("Warna", color = Muted, fontSize = 12.sp)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            CrosshairColors.forEach { c ->
                Box(Modifier.size(34.dp).clip(CircleShape).background(Color(c))
                    .then(if (cfg.color == c) Modifier.border(3.dp, Color.White, CircleShape) else Modifier)
                    .clickable { upd(cfg.copy(color = c)) })
            }
        }
        LabeledSlider("Warna custom (hue)", hue.toInt(), 0, 360) {
            hue = it.toFloat()
            upd(cfg.copy(color = android.graphics.Color.HSVToColor(floatArrayOf(hue, 1f, 1f))))
        }
    }

    PanelCard {
        LabeledSlider("Ukuran", cfg.size, 2, 60, " dp") { upd(cfg.copy(size = it)) }
        LabeledSlider("Ketebalan", cfg.thickness, 1, 8, " dp") { upd(cfg.copy(thickness = it)) }
        LabeledSlider("Gap tengah", cfg.gap, 0, 20, " dp") { upd(cfg.copy(gap = it)) }
        LabeledSlider("Opacity", cfg.opacity, 10, 100, "%") { upd(cfg.copy(opacity = it)) }
        LabeledSlider("Geser horizontal", cfg.offsetX, -60, 60, " dp") { upd(cfg.copy(offsetX = it)) }
        LabeledSlider("Geser vertikal", cfg.offsetY, -60, 60, " dp") { upd(cfg.copy(offsetY = it)) }
    }

    OutlinedButton(onClick = { upd(CrosshairConfig()) }, modifier = Modifier.fillMaxWidth()) {
        Text("Reset ke default", color = Cyan)
    }
    Text("Catatan: overlay crosshair bisa dianggap kecurangan oleh Garena. Gunakan dengan risiko sendiri.",
        color = Muted, fontSize = 11.sp)
}

@Composable
fun CrosshairPreview(cfg: CrosshairConfig) {
    Box(Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(20.dp))
        .background(Brush.linearGradient(listOf(Color(0xFF0E1A2B), Color(0xFF1B2E1F))))) {
        Canvas(Modifier.fillMaxSize()) {
            drawIntoCanvas { c ->
                CrosshairPainter.draw(c.nativeCanvas, size.width / 2f + cfg.offsetX * density,
                    size.height / 2f + cfg.offsetY * density, cfg, density)
            }
        }
    }
}

// ───────────────────────── SENSI ─────────────────────────

@Composable
fun SensiScreen() {
    val ctx = LocalContext.current
    var values by remember { mutableStateOf(SensiStore.load(ctx)) }
    fun upd(v: List<Int>) { values = v; SensiStore.save(ctx, v) }

    SectionTitle("SENSI LAB", "Atur sensi in-game tanpa ubah DPI")
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SENSI_PRESETS.forEach { (name, v) -> Chip(name, values == v) { upd(v) } }
    }
    PanelCard {
        SENSI_LABELS.forEachIndexed { i, label ->
            LabeledSlider(label, values[i], 0, 100) { n ->
                upd(values.toMutableList().also { it[i] = n })
            }
        }
    }
    PanelCard {
        Text("Cara pakai", fontWeight = FontWeight.Bold)
        Text("1. Atur angka di sini.\n2. Buka Free Fire → Pengaturan → Sensitivitas.\n" +
                "3. Samakan angkanya. Saat bermain, tekan tombol S di jendela mengambang untuk melihat angkanya.",
            color = Muted, fontSize = 12.sp)
    }
    PanelCard {
        Text("Biar layar terasa licin", fontWeight = FontWeight.Bold)
        Text("• Set refresh rate ke maksimum (Tools → Display).\n" +
                "• Matikan battery saver, aktifkan mode performa jika ada.\n" +
                "• Bersihkan layar & jari; gunakan screen protector yang licin.\n" +
                "• Tutup aplikasi latar belakang agar suhu tidak naik.",
            color = Muted, fontSize = 12.sp)
    }
    Text("Preset hanyalah titik awal. Android tidak mengizinkan app mengubah sensitivitas sentuh sistem " +
            "tanpa root, jadi penyesuaian dilakukan di dalam game.", color = Muted, fontSize = 11.sp)
}

// ───────────────────────── DEVICE ─────────────────────────

@Composable
fun DeviceScreen() {
    val ctx = LocalContext.current
    SectionTitle("DEVICE", "Ringkasan perangkat")
    InfoRow("Model", "${Build.MANUFACTURER} ${Build.MODEL}")
    InfoRow("Android", "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
    InfoRow("Refresh rate", remember { getRefreshInfo(ctx) })
    InfoRow("DPI", "Tidak diubah oleh SmoothX")

    SectionTitle("SHORTCUT", "Buka pengaturan sistem terkait")
    ToolCard("Display settings", "Naikkan refresh rate ke maksimum.", Icons.Default.DisplaySettings) {
        ctx.startActivity(Intent(Settings.ACTION_DISPLAY_SETTINGS))
    }
    ToolCard("Battery settings", "Matikan hemat baterai saat bermain.", Icons.Default.BatteryFull) {
        ctx.startActivity(Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS))
    }
    ToolCard("Jangan Ganggu", "Hindari notifikasi saat bermain.", Icons.Default.SportsEsports) {
        ctx.startActivity(Intent(Settings.ACTION_SETTINGS))
    }
    ToolCard("App information", "Izin & baterai SmoothX.", Icons.Default.AppSettingsAlt) {
        ctx.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.parse("package:" + ctx.packageName)))
    }
}

// ───────────────────────── KOMPONEN ─────────────────────────

@Composable
fun Header() {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Box(Modifier.size(44.dp).clip(RoundedCornerShape(14.dp))
            .background(Brush.linearGradient(listOf(Cyan, Color(0xFF3478FF)))),
            contentAlignment = Alignment.Center) {
            Icon(Icons.Default.Bolt, null, tint = Bg, modifier = Modifier.size(28.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text("SMOOTHX", fontSize = 19.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
            Text("GAMING OPTIMIZER", fontSize = 10.sp, color = Muted, letterSpacing = 1.5.sp)
        }
    }
}

@Composable
fun SectionTitle(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(title, color = Cyan, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.6.sp)
        Text(subtitle, color = Muted, fontSize = 12.sp)
    }
}

@Composable
fun PanelCard(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Panel).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
}

@Composable
fun Chip(text: String, selected: Boolean, onClick: () -> Unit) {
    Box(Modifier.clip(RoundedCornerShape(12.dp))
        .background(if (selected) Cyan else Color(0xFF1C2A3E))
        .clickable { onClick() }.padding(horizontal = 14.dp, vertical = 9.dp)) {
        Text(text, color = if (selected) Bg else Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun LabeledSlider(label: String, value: Int, min: Int, max: Int, unit: String = "", onChange: (Int) -> Unit) {
    Column {
        Row {
            Text(label, color = Muted, fontSize = 12.sp, modifier = Modifier.weight(1f))
            Text("$value$unit", color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        Slider(value = value.toFloat(), onValueChange = { onChange(it.roundToInt()) },
            valueRange = min.toFloat()..max.toFloat(),
            colors = SliderDefaults.colors(thumbColor = Cyan, activeTrackColor = Cyan,
                inactiveTrackColor = Color(0xFF26384B)))
    }
}

@Composable
fun ToolCard(title: String, desc: String, icon: ImageVector, action: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Panel)
        .clickable { action() }.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = Cyan, modifier = Modifier.size(27.dp))
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold)
            Text(desc, color = Muted, fontSize = 11.sp)
        }
        Icon(Icons.Default.ChevronRight, null, tint = Muted)
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Panel).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = Muted, fontSize = 12.sp, modifier = Modifier.weight(1f))
        Text(value, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
    }
}

// ───────────────────────── HELPER ─────────────────────────

fun findGame(context: Context): Intent? {
    val pm = context.packageManager
    return pm.getLaunchIntentForPackage("com.dts.freefireth")
        ?: pm.getLaunchIntentForPackage("com.dts.freefiremax")
}

fun getRefreshInfo(context: Context): String = try {
    val dm = context.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager
    val d = dm.getDisplay(Display.DEFAULT_DISPLAY)
    val cur = d.refreshRate.roundToInt()
    val max = d.supportedModes.maxOf { it.refreshRate }.roundToInt()
    "$cur Hz (maks $max Hz)"
} catch (_: Exception) { "Tidak tersedia" }
