package com.mhit77.fatiguetracker.ui.util

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val JP_DATE_FORMATTER: DateTimeFormatter =
    DateTimeFormatter.ofPattern("yyyy年M月d日(E)", Locale.JAPAN)

fun todayDateString(): String = LocalDate.now().toString()

fun formatDateJp(dateStr: String): String =
    try {
        LocalDate.parse(dateStr).format(JP_DATE_FORMATTER)
    } catch (e: Exception) {
        dateStr
    }

fun formatCm(value: Int?): String =
    if (value == null) "-" else String.format(Locale.US, "%.1fcm", value / 10f)
