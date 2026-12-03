package com.seeingu.app.service

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log

/**
 * Reads notifications posted by other apps (WhatsApp, Instagram, Facebook, ...).
 * v1 only logs them; capture/sync is stubbed. Grant via
 * Settings > Notification access, or:
 *   adb shell cmd notification allow_listener com.seeingu.app.debug/com.seeingu.app.service.SeeingUNotificationListener
 */
class SeeingUNotificationListener : NotificationListenerService() {

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val extras = sbn.notification.extras
        val title = extras.getString("android.title") ?: ""
        val text = extras.getCharSequence("android.text")?.toString() ?: ""
        Log.d(TAG, "captured from ${sbn.packageName}: $title / $text")
        // TODO: map package -> Source, persist, and sync to parent.
    }

    companion object { private const val TAG = "SeeingU/Listener" }
}
