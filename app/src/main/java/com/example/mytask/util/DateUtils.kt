package com.example.mytask.util

import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

object DateUtils {
    private val DATE_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

    fun formatVietnameseHeaderDate(
        date: LocalDate = LocalDate.now(ZoneId.systemDefault())
    ): String {
        val weekday = when (date.dayOfWeek) {
            DayOfWeek.MONDAY -> "Thứ Hai"
            DayOfWeek.TUESDAY -> "Thứ Ba"
            DayOfWeek.WEDNESDAY -> "Thứ Tư"
            DayOfWeek.THURSDAY -> "Thứ Năm"
            DayOfWeek.FRIDAY -> "Thứ Sáu"
            DayOfWeek.SATURDAY -> "Thứ Bảy"
            DayOfWeek.SUNDAY -> "Chủ Nhật"
            null -> ""
        }
        return "$weekday, ${date.format(DATE_FORMATTER)}"
    }

    fun formatDueDate(
        epochMillis: Long,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): String {
        val localDate = Instant.ofEpochMilli(epochMillis).atZone(zoneId).toLocalDate()
        return localDate.format(DATE_FORMATTER)
    }

    fun localDateToStartOfDayMillis(
        date: LocalDate,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Long {
        return date.atStartOfDay(zoneId).toInstant().toEpochMilli()
    }

    fun utcDatePickerMillisToLocalEpochMillis(
        utcMillis: Long,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Long {
        val selectedDate = Instant.ofEpochMilli(utcMillis).atZone(ZoneOffset.UTC).toLocalDate()
        return selectedDate.atStartOfDay(zoneId).toInstant().toEpochMilli()
    }

    fun localEpochMillisToUtcDatePickerMillis(
        localMillis: Long,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Long {
        val selectedDate = Instant.ofEpochMilli(localMillis).atZone(zoneId).toLocalDate()
        return selectedDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    }

    fun todayStartOfDayUtcMillis(
        today: LocalDate = LocalDate.now(ZoneId.systemDefault())
    ): Long {
        return today.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    }

    fun isOverdue(
        dueDateMillis: Long,
        isCompleted: Boolean,
        today: LocalDate = LocalDate.now(ZoneId.systemDefault()),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Boolean {
        if (isCompleted) return false
        val dueDate = Instant.ofEpochMilli(dueDateMillis).atZone(zoneId).toLocalDate()
        return dueDate.isBefore(today)
    }
}
