package eu.hxreborn.phdp.xposed.indicator

import android.content.ComponentName
import android.content.Context
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log

class NotificationPulse(
    private val onNew: () -> Unit,
) : NotificationListenerService() {
    private val seen = HashSet<String>()

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        // Skip ongoing items (downloads, music) and updates of one already shown
        if (sbn == null || sbn.isOngoing) return
        if (seen.add(sbn.key)) onNew()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        if (sbn != null) seen.remove(sbn.key)
    }

    fun detach() {
        runCatching {
            NotificationListenerService::class.java
                .getMethod("unregisterAsSystemService")
                .invoke(this)
        }
    }

    companion object {
        fun attach(
            context: Context,
            onNew: () -> Unit,
        ): NotificationPulse? =
            runCatching {
                val listener = NotificationPulse(onNew)
                NotificationListenerService::class.java
                    .getMethod(
                        "registerAsSystemService",
                        Context::class.java,
                        ComponentName::class.java,
                        Int::class.javaPrimitiveType,
                    ).invoke(
                        listener,
                        context,
                        ComponentName(context.packageName, NotificationPulse::class.java.name),
                        -1,
                    )
                listener
            }.onFailure { Log.e("PHDPNotify", "listener failed", it) }.getOrNull()
    }
}
