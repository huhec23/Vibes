package com.example.vibes.utils

import java.text.SimpleDateFormat
import java.util.*

// Date extensions
fun Long.toDateString(pattern: String = "dd/MM/yyyy"): String {
    val sdf = SimpleDateFormat(pattern, Locale.getDefault())
    return sdf.format(Date(this))
}

fun Long.toTimeString(): String {
    val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
    return sdf.format(Date(this))
}

fun String.toTimestamp(pattern: String = "dd/MM/yyyy"): Long {
    return try {
        val sdf = SimpleDateFormat(pattern, Locale.getDefault())
        sdf.parse(this)?.time ?: 0L
    } catch (e: Exception) {
        0L
    }
}

// String extensions
fun String.isValidEmail(): Boolean {
    return android.util.Patterns.EMAIL_ADDRESS.matcher(this).matches()
}

fun String.isValidPassword(): Boolean {
    return this.length >= 6
}

// Price formatting
fun Double?.toPriceString(currency: String = "EUR"): String {
    return if (this != null) {
        when (currency) {
            "EUR" -> "€%.2f".format(this)
            "USD" -> "$%.2f".format(this)
            else -> "%.2f %s".format(this, currency)
        }
    } else {
        "Gratis"
    }
}

fun formatPriceRange(min: Double?, max: Double?, currency: String = "EUR"): String {
    return when {
        min == null && max == null -> "Precio no disponible"
        min == null -> "Hasta ${max.toPriceString(currency)}"
        max == null -> "Desde ${min.toPriceString(currency)}"
        min == max -> min.toPriceString(currency)
        else -> "${min.toPriceString(currency)} - ${max.toPriceString(currency)}"
    }
}