package com.seeingu.app.data.model

/** Which side of SeeingU this device is running. */
enum class AppMode { UNSET, CHILD, PARENT }

enum class Source { WHATSAPP, INSTAGRAM, FACEBOOK, SYSTEM, OTHER }

/** A captured message or notification pulled from the child device. */
data class CapturedItem(
    val id: String,
    val source: Source,
    val title: String,
    val preview: String,
    val time: String,
    val flagReason: String? = null,
)

data class ChildProfile(
    val name: String,
    val device: String,
    val online: Boolean = true,
    val screenTime: String = "3h 42m",
)

data class DashboardData(
    val child: ChildProfile,
    val messages: List<CapturedItem>,
    val notifications: List<CapturedItem>,
) {
    val flagged: List<CapturedItem> get() = messages.filter { it.flagReason != null }
}
