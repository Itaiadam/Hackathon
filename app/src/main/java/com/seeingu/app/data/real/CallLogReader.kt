package com.seeingu.app.data.real

import android.content.Context
import android.content.pm.PackageManager
import android.provider.CallLog
import androidx.core.content.ContextCompat
import com.seeingu.app.data.model.CapturedItem
import com.seeingu.app.data.model.Direction
import com.seeingu.app.data.model.Source
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Reads the device's real call history via the CallLog content provider.
 * Needs android.permission.READ_CALL_LOG granted; without it this just
 * returns an empty list rather than crashing.
 */
class CallLogReader(private val context: Context) {

    fun hasPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, android.Manifest.permission.READ_CALL_LOG) ==
            PackageManager.PERMISSION_GRANTED

    /** Most recent [limit] calls, newest first. Empty if permission isn't granted. */
    fun readRecentCalls(limit: Int = 20): List<CapturedItem> {
        if (!hasPermission()) return emptyList()

        val projection = arrayOf(
            CallLog.Calls._ID,
            CallLog.Calls.CACHED_NAME,
            CallLog.Calls.NUMBER,
            CallLog.Calls.TYPE,
            CallLog.Calls.DATE,
            CallLog.Calls.DURATION,
        )
        val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())

        return try {
            context.contentResolver.query(
                CallLog.Calls.CONTENT_URI,
                projection,
                null,
                null,
                "${CallLog.Calls.DATE} DESC",
            )?.use { cursor ->
                val items = mutableListOf<CapturedItem>()
                val idCol = cursor.getColumnIndexOrThrow(CallLog.Calls._ID)
                val nameCol = cursor.getColumnIndexOrThrow(CallLog.Calls.CACHED_NAME)
                val numberCol = cursor.getColumnIndexOrThrow(CallLog.Calls.NUMBER)
                val typeCol = cursor.getColumnIndexOrThrow(CallLog.Calls.TYPE)
                val dateCol = cursor.getColumnIndexOrThrow(CallLog.Calls.DATE)
                val durationCol = cursor.getColumnIndexOrThrow(CallLog.Calls.DURATION)

                while (cursor.moveToNext() && items.size < limit) {
                    val name = cursor.getString(nameCol)
                    val number = cursor.getString(numberCol) ?: "Unknown number"
                    // Missed/rejected/voicemail aren't answered activity in either
                    // direction, so they get no Direction and don't count toward
                    // the OUTGOING_CALLS/INCOMING_CALLS/NO_CALLS flag rules.
                    val (typeLabel, direction) = when (cursor.getInt(typeCol)) {
                        CallLog.Calls.INCOMING_TYPE -> "Incoming call" to Direction.INCOMING
                        CallLog.Calls.OUTGOING_TYPE -> "Outgoing call" to Direction.OUTGOING
                        CallLog.Calls.MISSED_TYPE -> "Missed call" to null
                        CallLog.Calls.REJECTED_TYPE -> "Rejected call" to null
                        CallLog.Calls.VOICEMAIL_TYPE -> "Voicemail" to null
                        else -> "Call" to null
                    }
                    val durationSec = cursor.getInt(durationCol)
                    val durationText = if (durationSec > 0) " · ${durationSec / 60}m ${durationSec % 60}s" else ""
                    val time = timeFormat.format(Date(cursor.getLong(dateCol)))

                    items += CapturedItem(
                        id = "call_${cursor.getString(idCol)}",
                        source = Source.PHONE,
                        title = name?.takeIf { it.isNotBlank() } ?: number,
                        preview = "$typeLabel$durationText",
                        time = time,
                        direction = direction,
                    )
                }
                items
            } ?: emptyList()
        } catch (e: SecurityException) {
            emptyList()
        }
    }
}
