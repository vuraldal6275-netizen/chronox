package com.chronox.app

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import org.json.JSONArray
import org.json.JSONObject

class ChronoNotificationListener : NotificationListenerService() {
    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val n = sbn.notification
        val extras = n.extras
        val title = extras.getCharSequence("android.title")?.toString().orEmpty()
        val body = extras.getCharSequence("android.text")?.toString().orEmpty()
        if (title.isBlank() && body.isBlank()) return

        val prefs = getSharedPreferences("chronox", MODE_PRIVATE)
        val items = try { JSONArray(prefs.getString("items", "[]")) } catch (_: Exception) { JSONArray() }
        val item = JSONObject().apply {
            put("id", sbn.key)
            put("app", sbn.packageName)
            put("title", title)
            put("body", body)
            put("time", sbn.postTime)
        }
        // Aynı sistem bildirimi güncellenirse eski kaydı yenisiyle değiştir.
        val updated = JSONArray()
        for (i in 0 until items.length()) {
            val old = items.optJSONObject(i) ?: continue
            if (old.optString("id") != sbn.key) updated.put(old)
        }
        updated.put(item)
        prefs.edit().putString("items", updated.toString()).apply()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification) {
        // Bildirim kaldırıldığında ChronoX arşivinden otomatik silinmez.
    }
}
