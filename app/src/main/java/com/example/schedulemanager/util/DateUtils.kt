package com.example.schedulemanager.util

import java.util.Calendar

object DateUtils {
    
    fun getDaysInMonth(year: Int, month: Int): Int {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        return calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
    }
    
    fun getFirstDayOfMonth(year: Int, month: Int): Int {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        return calendar.get(Calendar.DAY_OF_WEEK)
    }
    
    fun getMonthName(month: Int): String {
        val monthNames = arrayOf(
            "一月", "二月", "三月", "四月", "五月", "六月",
            "七月", "八月", "九月", "十月", "十一月", "十二月"
        )
        return monthNames[month]
    }
    
    fun getWeekDayName(dayOfWeek: Int): String {
        val weekDayNames = arrayOf("日", "一", "二", "三", "四", "五", "六")
        return weekDayNames[dayOfWeek - 1]
    }
    
    fun isToday(year: Int, month: Int, day: Int): Boolean {
        val today = Calendar.getInstance()
        return today.get(Calendar.YEAR) == year &&
               today.get(Calendar.MONTH) == month &&
               today.get(Calendar.DAY_OF_MONTH) == day
    }
    
    fun formatTime(hour: Int, minute: Int): String {
        return String.format("%02d:%02d", hour, minute)
    }
    
    fun formatDate(year: Int, month: Int, day: Int): String {
        return String.format("%d年%d月%d日", year, month + 1, day)
    }
    
    fun getWeekDays(year: Int, month: Int, day: Int): List<CalendarDay> {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, day)
            firstDayOfWeek = Calendar.SUNDAY
        }
        
        val currentDayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
        calendar.add(Calendar.DAY_OF_MONTH, -(currentDayOfWeek - 1))
        
        val weekDays = mutableListOf<CalendarDay>()
        repeat(7) {
            weekDays.add(
                CalendarDay(
                    year = calendar.get(Calendar.YEAR),
                    month = calendar.get(Calendar.MONTH),
                    day = calendar.get(Calendar.DAY_OF_MONTH),
                    dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
                )
            )
            calendar.add(Calendar.DAY_OF_MONTH, 1)
        }
        return weekDays
    }
}

data class CalendarDay(
    val year: Int,
    val month: Int,
    val day: Int,
    val dayOfWeek: Int
)
