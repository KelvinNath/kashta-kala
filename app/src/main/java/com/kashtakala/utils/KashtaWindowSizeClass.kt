package com.kashtakala.utils

import android.app.Activity
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

/**
 * Bridges [calculateWindowSizeClass] which requires an [Activity].
 * Experimental window-size APIs are opted in here only.
 */
@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
@Composable
fun kashtaWindowSizeClass(): WindowSizeClass {
    val context = LocalContext.current
    return calculateWindowSizeClass(context as Activity)
}
