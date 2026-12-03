package com.seeingu.app.data.mock

import com.seeingu.app.data.model.ActivitySignals
import com.seeingu.app.data.model.CapturedItem
import com.seeingu.app.data.model.ChildProfile
import com.seeingu.app.data.model.DashboardData
import com.seeingu.app.data.model.Direction
import com.seeingu.app.data.model.Source
import com.seeingu.app.data.model.deriveActivitySignals

/**
 * All demo content lives here. Swap these lists for real capture + sync later;
 * nothing else in the UI needs to change.
 */
object MockData {

    // "Mom" is marked as family, so her messages/calls don't count toward the
    // activity signals below (see FlagRules.kt / ChildProfile.familyContacts).
    val child = ChildProfile(name = "Maya", device = "Pixel 7 · Android 14", familyContacts = listOf("Mom"))

    val messages = listOf(
        CapturedItem("m1", Source.WHATSAPP, "Mom", "Don't forget the dentist at 4pm!", "08:12", direction = Direction.INCOMING),
        CapturedItem("m2", Source.WHATSAPP, "Group: 7B Class", "Anyone done the math homework??", "08:40", direction = Direction.INCOMING),
        CapturedItem("m3", Source.WHATSAPP, "Unknown +972-5x-xxx", "hey, saw your profile, how old are you?", "09:05", direction = Direction.INCOMING),
        CapturedItem("m4", Source.INSTAGRAM, "Instagram DM · @jordan_", "send me a pic", "09:22", direction = Direction.INCOMING),
        CapturedItem("m5", Source.WHATSAPP, "Best friend Noa", "meet after school at the mall?", "10:01", direction = Direction.INCOMING),
        CapturedItem("m6", Source.FACEBOOK, "Facebook · Marketplace", "Your item 'bike' got a new message", "10:30", direction = Direction.INCOMING),
        // Maya's one reply today — to Noa's invite above.
        CapturedItem("m7", Source.WHATSAPP, "Best friend Noa", "sure, see you there!", "10:04", direction = Direction.OUTGOING),
    )

    val notifications = listOf(
        CapturedItem("n1", Source.INSTAGRAM, "Instagram", "jordan_ liked your photo", "09:23"),
        CapturedItem("n2", Source.OTHER, "Roblox", "Your friend invited you to a game", "11:40"),
        CapturedItem("n3", Source.OTHER, "TikTok", "New video from an account you follow", "12:05"),
        CapturedItem("n4", Source.FACEBOOK, "Facebook", "5 new notifications", "12:30"),
        CapturedItem("n5", Source.WHATSAPP, "WhatsApp", "3 new messages in 2 chats", "12:48"),
    )

    val calls = listOf(
        // Missed calls don't count toward either direction — nothing was actually answered.
        CapturedItem("c1", Source.PHONE, "Unknown +972-5x-xxx", "Missed call", "09:10"),
        CapturedItem("c2", Source.PHONE, "Mom", "Incoming call · 4m 12s", "13:45", direction = Direction.INCOMING),
        CapturedItem("c3", Source.PHONE, "Best friend Noa", "Outgoing call · 1m 02s", "17:30", direction = Direction.OUTGOING),
    )

    // The parts of today's activity signals that aren't derivable from messages/calls
    // alone yet (location, group membership, invite tracking, silence detection) — see
    // README "What to build next". Message/call counts below are overwritten by
    // deriveActivitySignals() from the real lists above.
    private val manualSignals = ActivitySignals(
        locationFollowsOnlyRoutine = true,
        unansweredChatCount = 1, // the unknown contact's message above went unanswered
        groupVeryActive = true, // "Group: 7B Class" has been busy
        participatingInGroup = false, // ...but Maya hasn't posted in it today
        hasPendingMeetupInvite = true, // Noa's "meet after school?" above
        respondedToMeetupInvite = true, // ...and Maya said yes
        hoursSinceLastIncomingContact = 2,
        initiatedContactAfterSilence = false,
    )

    val activitySignals = deriveActivitySignals(messages, calls, child.familyContacts, manualSignals)

    val dashboard = DashboardData(child, messages, notifications, calls, activitySignals)
}
