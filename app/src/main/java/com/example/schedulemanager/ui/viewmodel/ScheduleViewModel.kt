package com.example.schedulemanager.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.schedulemanager.data.entity.ScheduleEvent
import com.example.schedulemanager.data.repository.ScheduleRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar

sealed class CalendarViewMode {
    object Year : CalendarViewMode()
    object Month : CalendarViewMode()
    object Week : CalendarViewMode()
}

class ScheduleViewModel(private val repository: ScheduleRepository) : ViewModel() {

    private val _viewMode = MutableStateFlow<CalendarViewMode>(CalendarViewMode.Month)
    val viewMode: StateFlow<CalendarViewMode> = _viewMode.asStateFlow()

    private val _selectedYear = MutableStateFlow(Calendar.getInstance().get(Calendar.YEAR))
    val selectedYear: StateFlow<Int> = _selectedYear.asStateFlow()

    private val _selectedMonth = MutableStateFlow(Calendar.getInstance().get(Calendar.MONTH))
    val selectedMonth: StateFlow<Int> = _selectedMonth.asStateFlow()

    private val _selectedDay = MutableStateFlow(Calendar.getInstance().get(Calendar.DAY_OF_MONTH))
    val selectedDay: StateFlow<Int> = _selectedDay.asStateFlow()

    private val _eventsByDate = MutableStateFlow<List<ScheduleEvent>>(emptyList())
    val eventsByDate: StateFlow<List<ScheduleEvent>> = _eventsByDate.asStateFlow()

    private val _eventsByMonth = MutableStateFlow<List<ScheduleEvent>>(emptyList())
    val eventsByMonth: StateFlow<List<ScheduleEvent>> = _eventsByMonth.asStateFlow()

    private val _eventsByYear = MutableStateFlow<List<ScheduleEvent>>(emptyList())
    val eventsByYear: StateFlow<List<ScheduleEvent>> = _eventsByYear.asStateFlow()

    private val _searchResults = MutableStateFlow<List<ScheduleEvent>>(emptyList())
    val searchResults: StateFlow<List<ScheduleEvent>> = _searchResults.asStateFlow()

    fun setViewMode(mode: CalendarViewMode) {
        _viewMode.value = mode
        loadEvents()
    }

    fun setYear(year: Int) {
        _selectedYear.value = year
        loadEvents()
    }

    fun setMonth(month: Int) {
        _selectedMonth.value = month
        loadEvents()
    }

    fun setDay(day: Int) {
        _selectedDay.value = day
        loadEvents()
    }

    fun setDate(year: Int, month: Int, day: Int) {
        _selectedYear.value = year
        _selectedMonth.value = month
        _selectedDay.value = day
        loadEvents()
    }

    fun previousPeriod() {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.YEAR, _selectedYear.value)
            set(Calendar.MONTH, _selectedMonth.value)
            set(Calendar.DAY_OF_MONTH, _selectedDay.value)
        }
        
        when (_viewMode.value) {
            is CalendarViewMode.Year -> {
                calendar.add(Calendar.YEAR, -1)
            }
            is CalendarViewMode.Month -> {
                calendar.add(Calendar.MONTH, -1)
            }
            is CalendarViewMode.Week -> {
                calendar.add(Calendar.WEEK_OF_YEAR, -1)
            }
        }
        
        _selectedYear.value = calendar.get(Calendar.YEAR)
        _selectedMonth.value = calendar.get(Calendar.MONTH)
        _selectedDay.value = calendar.get(Calendar.DAY_OF_MONTH)
        loadEvents()
    }

    fun nextPeriod() {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.YEAR, _selectedYear.value)
            set(Calendar.MONTH, _selectedMonth.value)
            set(Calendar.DAY_OF_MONTH, _selectedDay.value)
        }
        
        when (_viewMode.value) {
            is CalendarViewMode.Year -> {
                calendar.add(Calendar.YEAR, 1)
            }
            is CalendarViewMode.Month -> {
                calendar.add(Calendar.MONTH, 1)
            }
            is CalendarViewMode.Week -> {
                calendar.add(Calendar.WEEK_OF_YEAR, 1)
            }
        }
        
        _selectedYear.value = calendar.get(Calendar.YEAR)
        _selectedMonth.value = calendar.get(Calendar.MONTH)
        _selectedDay.value = calendar.get(Calendar.DAY_OF_MONTH)
        loadEvents()
    }

    fun goToToday() {
        val calendar = Calendar.getInstance()
        _selectedYear.value = calendar.get(Calendar.YEAR)
        _selectedMonth.value = calendar.get(Calendar.MONTH)
        _selectedDay.value = calendar.get(Calendar.DAY_OF_MONTH)
        loadEvents()
    }

    private fun loadEvents() {
        viewModelScope.launch {
            val year = _selectedYear.value
            val month = _selectedMonth.value
            val day = _selectedDay.value
            
            repository.getEventsByDate(year, month, day).collect { events ->
                _eventsByDate.value = events
            }
        }
        
        viewModelScope.launch {
            repository.getEventsByMonth(_selectedYear.value, _selectedMonth.value).collect { events ->
                _eventsByMonth.value = events
            }
        }
        
        viewModelScope.launch {
            repository.getEventsByYear(_selectedYear.value).collect { events ->
                _eventsByYear.value = events
            }
        }
    }

    fun searchEvents(query: String) {
        if (query.isBlank()) {
            _searchResults.value = emptyList()
            return
        }
        viewModelScope.launch {
            repository.searchEvents(query).collect { events ->
                _searchResults.value = events
            }
        }
    }

    fun clearSearch() {
        _searchResults.value = emptyList()
    }

    suspend fun insertEvent(event: ScheduleEvent): Long {
        return repository.insertEvent(event)
    }

    suspend fun updateEvent(event: ScheduleEvent) {
        repository.updateEvent(event)
    }

    suspend fun deleteEvent(event: ScheduleEvent) {
        repository.deleteEvent(event)
    }

    suspend fun getEventById(eventId: Long): ScheduleEvent? {
        return repository.getEventById(eventId)
    }

    init {
        loadEvents()
    }
}
