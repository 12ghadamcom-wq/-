package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Warm "Paper & Ink" Persian Stationery Palette
val PersianTeal = Color(0xFF0F5C5C)
val PersianTealLight = Color(0xFF287D7B)
val PersianTealContainer = Color(0xFFCDE9E6)
val OnPersianTealContainer = Color(0xFF063333)

val TerracottaGold = Color(0xFFB86B35)
val TerracottaContainer = Color(0xFFF9E4D2)
val OnTerracottaContainer = Color(0xFF472006)

val SaffronAmber = Color(0xFFD1962F)
val SaffronContainer = Color(0xFFF9ECCD)

val ParchmentBg = Color(0xFFFBF8F1)
val ParchmentSurface = Color(0xFFF5EFE3)
val ParchmentCard = Color(0xFFFFFFFF)
val ParchmentCardWarm = Color(0xFFF7F2E7)
val ParchmentOutline = Color(0xFFDAD1C1)
val ParchmentOutlineVariant = Color(0xFFEAE2D3)
val InkDark = Color(0xFF1E1B18)
val InkMuted = Color(0xFF5F584E)

// Dark Mode ("شب‌نامه") Palette
val NightBg = Color(0xFF121616)
val NightSurface = Color(0xFF191F1F)
val NightCard = Color(0xFF212929)
val NightOutline = Color(0xFF394443)
val NightInk = Color(0xFFF0EAE0)
val NightInkMuted = Color(0xFFA9B2AE)
val NightTeal = Color(0xFF68C7C1)
val NightTealContainer = Color(0xFF144543)
val NightOnTealContainer = Color(0xFFC5F0ED)
val NightTerracotta = Color(0xFFE69D6C)
val NightTerracottaContainer = Color(0xFF4E2A12)

// Score Semantic Band Colors
val ScoreLowColor = Color(0xFFC75146)
val ScoreMidColor = Color(0xFFD48B29)
val ScoreGoodColor = Color(0xFF2B7A78)
val ScoreGreatColor = Color(0xFF1B7F5A)

fun scoreColorFor(score: Int): Color =
  when {
    score <= 25 -> ScoreLowColor
    score <= 50 -> ScoreMidColor
    score <= 75 -> ScoreGoodColor
    else -> ScoreGreatColor
  }
