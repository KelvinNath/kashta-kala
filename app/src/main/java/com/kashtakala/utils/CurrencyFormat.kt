package com.kashtakala.utils

import java.text.NumberFormat
import java.util.Locale

private val inrFormat: NumberFormat =
    NumberFormat.getCurrencyInstance(Locale("en", "IN")).apply {
        maximumFractionDigits = 0
    }

fun formatInr(amount: Float): String = inrFormat.format(amount.toDouble())
