package com.kashtakala.utils

import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass

fun catalogColumnCount(widthClass: WindowWidthSizeClass): Int =
    when (widthClass) {
        WindowWidthSizeClass.Compact -> 2
        WindowWidthSizeClass.Medium -> 3
        else -> 4
    }

fun portfolioColumnCount(widthClass: WindowWidthSizeClass): Int =
    when (widthClass) {
        WindowWidthSizeClass.Compact -> 2
        WindowWidthSizeClass.Medium -> 3
        else -> 5
    }
