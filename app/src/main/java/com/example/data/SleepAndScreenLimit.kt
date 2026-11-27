package com.example.data

import java.util.Locale

enum class ScreenViewLimitOption(
    val minutes: Int,
    val label: String,
    val badgeEmoji: String
) {
    TANPA_WAKTU(0, "Tanpa Waktu", "♾️"),
    MENIT_5(5, "5 Menit", "⏱️"),
    MENIT_30(30, "30 Menit", "🕒"),
    MENIT_40(40, "40 Menit", "⏳"),
    MENIT_60(60, "60 Menit", "🕐");

    companion object {
        fun fromNameOrDefault(raw: String?): ScreenViewLimitOption {
            return entries.firstOrNull { it.name == raw } ?: TANPA_WAKTU
        }
    }
}

enum class SleepTriggerReason {
    VIEW_LIMIT_EXPIRED,
    NIGHT_20_00,
    NOON_12_00,
    MANUAL_PREVIEW
}

data class SleepAndLimitSettings(
    val sleepNight20Enabled: Boolean = false,
    val sleepNoon12Enabled: Boolean = false,
    val viewLimitOption: ScreenViewLimitOption = ScreenViewLimitOption.TANPA_WAKTU,
    val viewLimitStartedAtMs: Long = 0L,
    val sleepDismissedUntilMs: Long = 0L
)

fun isWithinNightSleepWindow(hour24: Int): Boolean {
    return hour24 >= 20 || hour24 < 5
}

fun isWithinNoonSleepWindow(hour24: Int): Boolean {
    return hour24 in 12..13
}

fun remainingViewLimitSeconds(
    option: ScreenViewLimitOption,
    startedAtMs: Long,
    nowMs: Long
): Long? {
    if (option == ScreenViewLimitOption.TANPA_WAKTU || option.minutes <= 0) {
        return null
    }
    if (startedAtMs <= 0L) {
        return option.minutes * 60L
    }
    val totalSeconds = option.minutes * 60L
    val elapsedSeconds = ((nowMs - startedAtMs).coerceAtLeast(0L)) / 1_000L
    return (totalSeconds - elapsedSeconds).coerceAtLeast(0L)
}

fun evaluateSleepTrigger(
    settings: SleepAndLimitSettings,
    nowMs: Long,
    hour24: Int
): SleepTriggerReason? {
    val remaining = remainingViewLimitSeconds(
        option = settings.viewLimitOption,
        startedAtMs = settings.viewLimitStartedAtMs,
        nowMs = nowMs
    )
    if (remaining != null && remaining <= 0L) {
        return SleepTriggerReason.VIEW_LIMIT_EXPIRED
    }
    if (nowMs >= settings.sleepDismissedUntilMs) {
        if (settings.sleepNight20Enabled && isWithinNightSleepWindow(hour24)) {
            return SleepTriggerReason.NIGHT_20_00
        }
        if (settings.sleepNoon12Enabled && isWithinNoonSleepWindow(hour24)) {
            return SleepTriggerReason.NOON_12_00
        }
    }
    return null
}

fun formatCountdownSeconds(seconds: Long): String {
    val safe = seconds.coerceAtLeast(0L)
    val mins = safe / 60L
    val secs = safe % 60L
    return String.format(Locale.US, "%02d:%02d", mins, secs)
}
