package com.mhit77.fatiguetracker.ui.theme

import androidx.compose.ui.graphics.Brush

/**
 * Returns a vertical gradient that reflects the time of day, so the app's
 * backdrop drifts from warm morning tones to a calm indigo at night.
 */
fun timeOfDayBrush(hour: Int): Brush {
    val (top, bottom) = when (hour) {
        in 5..10 -> MorningGradientTop to MorningGradientBottom
        in 11..16 -> DayGradientTop to DayGradientBottom
        in 17..20 -> EveningGradientTop to EveningGradientBottom
        else -> NightGradientTop to NightGradientBottom
    }
    return Brush.verticalGradient(listOf(top, bottom))
}
