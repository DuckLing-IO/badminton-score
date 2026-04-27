package com.badminton.util

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters

object TimeRangeHelper {

    fun getDayRange(timestamp: Long): Pair<Long, Long> {
        val date = Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault()).toLocalDate()
        val start = date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val end = date.atTime(LocalTime.MAX).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        return start to end
    }

    fun getWeekRange(timestamp: Long): Pair<Long, Long> {
        val date = Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault()).toLocalDate()
        val monday = date.with(TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY))
        val sunday = date.with(TemporalAdjusters.nextOrSame(java.time.DayOfWeek.SUNDAY))
        val start = monday.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val end = sunday.atTime(LocalTime.MAX).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        return start to end
    }

    fun getMonthRange(timestamp: Long): Pair<Long, Long> {
        val date = Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault()).toLocalDate()
        val firstDay = date.withDayOfMonth(1)
        val lastDay = date.with(TemporalAdjusters.lastDayOfMonth())
        val start = firstDay.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val end = lastDay.atTime(LocalTime.MAX).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        return start to end
    }

    fun getYearRange(timestamp: Long): Pair<Long, Long> {
        val date = Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault()).toLocalDate()
        val firstDay = date.withDayOfYear(1)
        val lastDay = date.with(TemporalAdjusters.lastDayOfYear())
        val start = firstDay.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val end = lastDay.atTime(LocalTime.MAX).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        return start to end
    }

    fun getRangeByTab(tabIndex: Int, timestamp: Long = System.currentTimeMillis()): Pair<Long, Long> {
        return when (tabIndex) {
            0 -> getDayRange(timestamp)
            1 -> getWeekRange(timestamp)
            2 -> getMonthRange(timestamp)
            3 -> getYearRange(timestamp)
            else -> getDayRange(timestamp)
        }
    }
}
