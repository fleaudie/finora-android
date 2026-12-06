package com.fleaudie.finora.feature.categories

import androidx.compose.ui.graphics.Color
import com.fleaudie.finora.R
import com.fleaudie.finora.core.model.CategoryColor

internal fun CategoryColor.toComposeColor(darkTheme: Boolean): Color =
    if (darkTheme) {
        darkColor
    } else {
        lightColor
    }

private val CategoryColor.lightColor: Color
    get() =
        when (this) {
            CategoryColor.GREEN -> Color(0xFF267A53)
            CategoryColor.BLUE -> Color(0xFF2865B0)
            CategoryColor.PURPLE -> Color(0xFF7651B8)
            CategoryColor.PINK -> Color(0xFFB84679)
            CategoryColor.ORANGE -> Color(0xFFB86A24)
            CategoryColor.YELLOW -> Color(0xFF94701B)
            CategoryColor.RED -> Color(0xFFC34646)
            CategoryColor.TEAL -> Color(0xFF247E87)
            CategoryColor.GRAY -> Color(0xFF64748B)
        }

private val CategoryColor.darkColor: Color
    get() =
        when (this) {
            CategoryColor.GREEN -> Color(0xFF83D5AC)
            CategoryColor.BLUE -> Color(0xFF8AB8F5)
            CategoryColor.PURPLE -> Color(0xFFBEA4F5)
            CategoryColor.PINK -> Color(0xFFF0A0C5)
            CategoryColor.ORANGE -> Color(0xFFF4B477)
            CategoryColor.YELLOW -> Color(0xFFE9CD79)
            CategoryColor.RED -> Color(0xFFF49A9A)
            CategoryColor.TEAL -> Color(0xFF83D5DB)
            CategoryColor.GRAY -> Color(0xFFB0BED0)
        }

internal val CategoryColor.labelRes: Int
    get() =
        when (this) {
            CategoryColor.GREEN -> R.string.category_color_green
            CategoryColor.BLUE -> R.string.category_color_blue
            CategoryColor.PURPLE -> R.string.category_color_purple
            CategoryColor.PINK -> R.string.category_color_pink
            CategoryColor.ORANGE -> R.string.category_color_orange
            CategoryColor.YELLOW -> R.string.category_color_yellow
            CategoryColor.RED -> R.string.category_color_red
            CategoryColor.TEAL -> R.string.category_color_teal
            CategoryColor.GRAY -> R.string.category_color_gray
        }
