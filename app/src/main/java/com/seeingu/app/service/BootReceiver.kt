package com.seeingu.app.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Restart background collection after the child device reboots. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            MonitoringForegroundService.start(context)
        }
    }
}
