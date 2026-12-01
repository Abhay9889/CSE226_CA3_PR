package com.rent2ride.app.util

import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

object DateUtils {
    private val isoFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    private val displayFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy")
    private val shortFormatter = DateTimeFormatter.ofPattern("dd MMM")

    fun formatDate(dateStr: String): String {
        return try {
            val date = LocalDate.parse(dateStr, isoFormatter)
            date.format(displayFormatter)
        } catch (e: Exception) {
            dateStr
        }
    }

    fun formatDateShort(dateStr: String): String {
        return try {
            val date = LocalDate.parse(dateStr, isoFormatter)
            date.format(shortFormatter)
        } catch (e: Exception) {
            dateStr
        }
    }

    fun daysBetween(startDate: String, endDate: String): Long {
        return try {
            val start = LocalDate.parse(startDate, isoFormatter)
            val end = LocalDate.parse(endDate, isoFormatter)
            ChronoUnit.DAYS.between(start, end)
        } catch (e: Exception) {
            0L
        }
    }

    fun formatPrice(amount: Double): String {
        val formatter = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
        return formatter.format(amount)
    }

    fun formatPriceShort(amount: Double): String {
        return "₹${String.format("%.0f", amount)}"
    }

    fun todayString(): String = LocalDate.now().format(isoFormatter)

    fun tomorrowString(): String = LocalDate.now().plusDays(1).format(isoFormatter)

    fun localDateToString(date: LocalDate): String = date.format(isoFormatter)
}
