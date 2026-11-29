package com.vibe.launcher

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.content.Intent

data class ShadeNotification(
    val key: String,
    val pkg: String,
    val appLabel: String,
    val title: String,
    val text: String,
    val time: Long,
    val groupKey: String?,
    val clearable: Boolean
)

class IslandNotificationService : NotificationListenerService() {
    companion object {
        val active = LinkedHashMap<String, ShadeNotification>()
        @Volatile var instance: IslandNotificationService? = null
        fun snapshot(): List<ShadeNotification> = synchronized(active) { active.values.toList().sortedByDescending { it.time } }
        fun clearAll() { instance?.clearAllSafe() }
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        instance = this
        syncActive()
    }

    override fun onListenerDisconnected() {
        if (instance === this) instance = null
        super.onListenerDisconnected()
    }

    private fun syncActive() {
        try {
            val list = activeNotifications ?: return
            synchronized(active) {
                active.clear()
                list.forEach { addOrUpdate(it) }
            }
            notifyChanged()
        } catch (_: Exception) {}
    }

    private fun addOrUpdate(sbn: StatusBarNotification) {
        val pkg = sbn.packageName ?: return
        val extras = sbn.notification?.extras
        val title = extras?.getCharSequence(Notification.EXTRA_TITLE)?.toString()
            ?: extras?.getCharSequence(Notification.EXTRA_TEXT)?.toString() ?: ""
        val text = extras?.getCharSequence(Notification.EXTRA_TEXT)?.toString()
            ?: extras?.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString() ?: ""
        if (title.isBlank() && text.isBlank()) return
        val appLabel = try { packageManager.getApplicationLabel(packageManager.getApplicationInfo(pkg, 0)).toString() } catch (_: Exception) { pkg }
        active[sbn.key ?: "${pkg}_${sbn.id}"] = ShadeNotification(
            key = sbn.key ?: "${pkg}_${sbn.id}",
            pkg = pkg,
            appLabel = appLabel,
            title = title,
            text = text,
            time = sbn.postTime,
            groupKey = sbn.notification?.group,
            clearable = sbn.isClearable
        )
    }

    private fun notifyChanged() {
        try { sendBroadcast(Intent("com.vibe.launcher.SHADE_CHANGED").setPackage(packageName)) } catch (_: Exception) {}
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        sbn ?: return
        val pkg = sbn.packageName ?: return
        synchronized(active) { addOrUpdate(sbn) }
        notifyChanged()
        // keep island behavior
        val extras = sbn.notification?.extras
        val title = extras?.getCharSequence("android.title")?.toString() ?: ""
        val text = extras?.getCharSequence("android.text")?.toString() ?: ""
        val category = sbn.notification?.category
        val isMedia = category == android.app.Notification.CATEGORY_TRANSPORT || pkg.contains("music") || pkg.contains("spotify") || pkg.contains("youtube") || pkg.contains("soundcloud")
        val isCall = category == android.app.Notification.CATEGORY_CALL
        val isRecord = pkg.contains("screenrecord") || title.contains("запис", true) || title.contains("record", true)
        val state = when { isCall -> "call"; isRecord -> "record"; isMedia -> "music"; else -> null }
        if (state != null) {
            val i = Intent("com.vibe.launcher.ISLAND_EVENT")
            i.setPackage(packageName)
            i.putExtra("state", state)
            i.putExtra("title", title)
            i.putExtra("text", text)
            i.putExtra("pkg", pkg)
            sendBroadcast(i)
        }
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        sbn ?: return
        synchronized(active) { active.remove(sbn.key ?: "${sbn.packageName}_${sbn.id}") }
        notifyChanged()
        val category = sbn.notification?.category
        if (category == android.app.Notification.CATEGORY_TRANSPORT || category == android.app.Notification.CATEGORY_CALL) {
            val i = Intent("com.vibe.launcher.ISLAND_EVENT")
            i.setPackage(packageName)
            i.putExtra("state", "idle")
            sendBroadcast(i)
        }
    }

    fun clearAllSafe() { try { cancelAllNotifications() } catch (_: Exception) {} }
}
