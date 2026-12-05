package com.chronox.app

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ChronoXScreen() }
    }
}

data class Notice(val id: String, val app: String, val title: String, val body: String, val time: Long)

@Composable
fun ChronoXScreen() {
    val context = LocalContext.current
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var refresh by remember { mutableIntStateOf(0) }
    var notices by remember { mutableStateOf(emptyList<Notice>()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            delay(1000)
        }
    }
    LaunchedEffect(refresh) {
        val raw = context.getSharedPreferences("chronox", 0).getString("items", "[]") ?: "[]"
        notices = try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                Notice(o.optString("id"), o.optString("app"), o.optString("title"),
                    o.optString("body"), o.optLong("time"))
            }.sortedByDescending { it.time }
        } catch (_: Exception) { emptyList() }
    }
    val clock = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(now))
    val date = SimpleDateFormat("EEEE, d MMMM", Locale("tr"))
        .format(Date(now)).replaceFirstChar { it.uppercase() }

    MaterialTheme(colorScheme = darkColorScheme()) {
        Surface(Modifier.fillMaxSize()) {
            Column(Modifier.fillMaxSize().padding(20.dp)) {
                Text("ChronoX", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(26.dp))
                Text(clock, fontSize = 64.sp, fontWeight = FontWeight.Light)
                Text(date, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(24.dp))
                Button(onClick = { context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) },
                    modifier = Modifier.fillMaxWidth()) {
                    Text("Bildirim erişimini etkinleştir")
                }
                Row(Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Bildirimler", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("${notices.size} kayıt")
                }
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(notices, key = { it.id }) { n ->
                        ElevatedCard(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(14.dp)) {
                                Text(n.title.ifBlank { n.app }, fontWeight = FontWeight.Bold)
                                if (n.body.isNotBlank()) Text(n.body, style = MaterialTheme.typography.bodyMedium)
                                Text(SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(n.time)),
                                    style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
                if (notices.isEmpty()) {
                    Text("Bildirimler burada en yeniden eskiye sıralanacak.", modifier = Modifier.padding(top = 8.dp))
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = {
                    context.getSharedPreferences("chronox", 0).edit().remove("items").apply()
                    refresh++
                }, modifier = Modifier.fillMaxWidth()) { Text("Arşivi temizle") }
                TextButton(onClick = { refresh++ }, modifier = Modifier.align(Alignment.End)) { Text("Yenile") }
            }
        }
    }
}
