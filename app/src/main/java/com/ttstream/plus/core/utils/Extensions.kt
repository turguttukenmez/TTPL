package com.ttstream.plus.core.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// String yardımcı fonksiyonları
fun String.isValidUrl(): Boolean =
    startsWith("http://") || startsWith("https://")

fun String.toSafeFileName(): String =
    replace(Regex("[^a-zA-Z0-9._-]"), "_")

// Tarih biçimlendirme
fun Long.toFormattedTime(): String {
    val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
    return sdf.format(Date(this))
}

fun Long.toFormattedDate(): String {
    val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    return sdf.format(Date(this))
}

// EPG zaman hesabı
fun Long.toEpgProgress(start: Long, end: Long): Float {
    if (end <= start) return 0f
    val now = System.currentTimeMillis()
    return ((now - start).toFloat() / (end - start).toFloat()).coerceIn(0f, 1f)
}

// Süre biçimlendirme (dakika -> "1s 30dk")
fun Int.toFormattedDuration(): String {
    val hours = this / 60
    val mins  = this % 60
    return if (hours > 0) "${hours}h ${mins}m" else "${mins}m"
}