package com.smoothx.gaming

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.content.Context
import android.os.Build
import android.view.Display
import android.view.WindowManager as WM

private val Bg = Color(0xFF080D17)
private val Panel = Color(0xFF121C2B)
private val Cyan = Color(0xFF35D9FF)
private val Muted = Color(0xFF91A2B8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(8,13,23)
        window.navigationBarColor = android.graphics.Color.rgb(8,13,23)
        setContent { SmoothXApp() }
    }
}

@Composable
fun SmoothXApp() {
    val context = LocalContext.current
    var boosted by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableStateOf(0) }
    var gameFound by remember { mutableStateOf(findGame(context) != null) }
    val refresh = remember { getRefreshRate(context) }
    val progress by animateFloatAsState(if (boosted) 1f else 0f, label = "boost")
    MaterialTheme(colorScheme = darkColorScheme(
        background = Bg, surface = Panel, primary = Cyan,
        onBackground = Color.White, onSurface = Color.White
    )) {
        Scaffold(
            containerColor = Bg,
            bottomBar = {
                NavigationBar(containerColor = Color(0xFF0D1522), contentColor = Cyan) {
                    NavigationBarItem(selected = selectedTab == 0, onClick = { selectedTab = 0 },
                        icon = { Icon(Icons.Default.Dashboard, null) }, label = { Text("Home") })
                    NavigationBarItem(selected = selectedTab == 1, onClick = { selectedTab = 1 },
                        icon = { Icon(Icons.Default.Tune, null) }, label = { Text("Tools") })
                    NavigationBarItem(selected = selectedTab == 2, onClick = { selectedTab = 2 },
                        icon = { Icon(Icons.Default.Info, null) }, label = { Text("Device") })
                }
            }
        ) { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item { Header() }
                when (selectedTab) {
                    0 -> {
                        item {
                            HeroCard(boosted, progress) {
                                // Only performs safe, reversible app-level actions.
                                boosted = !boosted
                            }
                        }
                        item { SectionTitle("GAME LAUNCHER", "Pilih game untuk mulai") }
                        item {
                            GameCard(gameFound) {
                                val launch = findGame(context)
                                if (launch != null) context.startActivity(launch)
                                else {
                                    context.startActivity(Intent(Intent.ACTION_VIEW,
                                        Uri.parse("https://play.google.com/store/apps/details?id=com.dts.freefireth")))
                                }
                            }
                        }
                        item { SectionTitle("QUICK STATUS", "Informasi perangkat saat ini") }
                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Box(Modifier.weight(1f)) {
                                    MetricCard("Refresh rate", refresh, "Display")
                                }
                                Box(Modifier.weight(1f)) {
                                    MetricCard("DPI", "Tidak diubah", "System safe")
                                }
                            }
                        }
                        item {
                            Text("SmoothX tidak mengubah DPI, resolusi, file game, atau memori Free Fire.",
                                color = Muted, fontSize = 12.sp)
                        }
                    }
                    1 -> {
                        item { SectionTitle("OPTIMIZATION TOOLS", "Kontrol aman untuk sesi bermain") }
                        item { ToolCard("Gaming mode", "Aktifkan mode Jangan Ganggu secara manual melalui Pengaturan.", Icons.Default.SportsEsports) {
                            context.startActivity(Intent(Settings.ACTION_SETTINGS))
                        } }
                        item { ToolCard("Display settings", "Periksa refresh rate yang tersedia di perangkat.", Icons.Default.DisplaySettings) {
                            context.startActivity(Intent(Settings.ACTION_DISPLAY_SETTINGS))
                        } }
                        item { ToolCard("Battery settings", "Gunakan mode performa jika disediakan produsen perangkat.", Icons.Default.BatteryFull) {
                            context.startActivity(Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS))
                        } }
                        item { ToolCard("App information", "Kelola izin dan penggunaan baterai SmoothX.", Icons.Default.AppSettingsAlt) {
                            context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.parse("package:" + context.packageName)))
                        } }
                        item { Text("Catatan: Android membatasi aplikasi pihak ketiga untuk memaksa FPS, mengubah sensitivitas sentuhan global, atau membersihkan RAM aplikasi lain.", color = Muted, fontSize = 12.sp) }
                    }
                    else -> {
                        item { SectionTitle("DEVICE OVERVIEW", "Ringkasan hardware dan layar") }
                        item { InfoRow("Model", "${Build.MANUFACTURER} ${Build.MODEL}") }
                        item { InfoRow("Android", "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})") }
                        item { InfoRow("Refresh rate", refresh) }
                        item { InfoRow("DPI", "Tidak disentuh oleh SmoothX") }
                        item { InfoRow("Game package", if (gameFound) "Free Fire terdeteksi" else "Belum terdeteksi") }
                        item { Text("Refresh rate adalah kemampuan layar, bukan pengukuran FPS game. FPS aktual bergantung pada perangkat, suhu, dan pengaturan game.", color = Muted, fontSize = 12.sp) }
                    }
                }
            }
        }
    }
}

@Composable
fun Header() {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Box(Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(
            Brush.linearGradient(listOf(Cyan, Color(0xFF3478FF)))), contentAlignment = Alignment.Center) {
            Icon(Icons.Default.Bolt, null, tint = Bg, modifier = Modifier.size(28.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("SMOOTHX", fontSize = 19.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
            Text("GAMING OPTIMIZER", fontSize = 10.sp, color = Muted, letterSpacing = 1.5.sp)
        }
        Surface(color = Color(0xFF102B31), shape = CircleShape) {
            Text("● READY", color = Cyan, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
        }
    }
}

@Composable
fun HeroCard(boosted: Boolean, progress: Float, onBoost: () -> Unit) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp))
        .background(Brush.linearGradient(listOf(Color(0xFF172C43), Color(0xFF101A2A), Color(0xFF102B35))))
        .padding(22.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("YOUR GAME,\nFEEL SMOOTHER.", fontSize = 25.sp, lineHeight = 30.sp,
                    fontWeight = FontWeight.ExtraBold)
                Text("Optimasi aman tanpa ubah DPI", color = Muted, fontSize = 12.sp)
            }
            Icon(Icons.Default.Speed, null, tint = Cyan, modifier = Modifier.size(54.dp))
        }
        LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(5.dp)
            .clip(CircleShape), color = Cyan, trackColor = Color(0xFF26384B))
        Button(onClick = onBoost, modifier = Modifier.fillMaxWidth().height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = if (boosted) Color(0xFF244153) else Cyan),
            shape = RoundedCornerShape(15.dp)) {
            Icon(if (boosted) Icons.Default.CheckCircle else Icons.Default.Bolt, null,
                tint = if (boosted) Cyan else Bg)
            Spacer(Modifier.width(8.dp))
            Text(if (boosted) "SAFE MODE ACTIVE" else "ACTIVATE SMOOTH MODE",
                color = if (boosted) Color.White else Bg, fontWeight = FontWeight.Bold)
        }
        Text(if (boosted) "Mode tampilan aplikasi aktif. Tidak ada perubahan sistem yang dipaksakan."
            else "Satu sentuhan untuk mengaktifkan tampilan mode gaming SmoothX.",
            color = Muted, fontSize = 11.sp)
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
fun GameCard(found: Boolean, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Panel).clickable { onClick() }
        .padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)).background(Color(0xFF26344A)),
            contentAlignment = Alignment.Center) {
            Icon(Icons.Default.SportsEsports, null, tint = Cyan, modifier = Modifier.size(27.dp))
        }
        Spacer(Modifier.width(13.dp))
        Column(Modifier.weight(1f)) {
            Text("Free Fire", fontWeight = FontWeight.Bold)
            Text(if (found) "Game terdeteksi • Tap untuk buka" else "Buka halaman instalasi game",
                color = Muted, fontSize = 11.sp)
        }
        Icon(Icons.Default.PlayArrow, null, tint = Cyan)
    }
}

@Composable
fun MetricCard(title: String, value: String, note: String) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Panel).padding(16.dp)) {
        Text(title, color = Muted, fontSize = 11.sp)
        Spacer(Modifier.height(8.dp))
        Text(value, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Cyan)
        Text(note, color = Muted, fontSize = 10.sp)
    }
}

@Composable
fun ToolCard(title: String, desc: String, icon: androidx.compose.ui.graphics.vector.ImageVector, action: () -> Unit) {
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

fun findGame(context: Context): Intent? {
    val pm = context.packageManager
    return pm.getLaunchIntentForPackage("com.dts.freefireth")
        ?: pm.getLaunchIntentForPackage("com.dts.freefiremax")
}

fun getRefreshRate(context: Context): String {
    return try {
        val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val rate = if (Build.VERSION.SDK_INT >= 30) wm.defaultDisplay.refreshRate else wm.defaultDisplay.refreshRate
        "${rate.toInt()} Hz"
    } catch (_: Exception) { "Tidak tersedia" }
}
