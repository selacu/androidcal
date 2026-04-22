package com.example.schedulemanager.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.schedulemanager.data.entity.ScheduleEvent
import com.example.schedulemanager.ui.viewmodel.CalendarViewMode
import com.example.schedulemanager.ui.viewmodel.ScheduleViewModel
import com.example.schedulemanager.util.CalendarDay
import com.example.schedulemanager.util.DateUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    viewModel: ScheduleViewModel,
    onAddEvent: () -> Unit,
    onEditEvent: (Long) -> Unit,
    onSearch: () -> Unit
) {
    val viewMode by viewModel.viewMode
    val selectedYear by viewModel.selectedYear
    val selectedMonth by viewModel.selectedMonth
    val selectedDay by viewModel.selectedDay
    val eventsByDate by viewModel.eventsByDate
    val eventsByMonth by viewModel.eventsByMonth
    val eventsByYear by viewModel.eventsByYear

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("日程管理") },
                actions = {
                    IconButton(onClick = onSearch) {
                        Icon(Icons.Default.Search, contentDescription = "搜索")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddEvent) {
                Icon(Icons.Default.Add, contentDescription = "添加事项")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            ViewModeSelector(
                viewMode = viewMode,
                onViewModeChange = { viewModel.setViewMode(it) }
            )

            DateNavigation(
                viewMode = viewMode,
                year = selectedYear,
                month = selectedMonth,
                day = selectedDay,
                onPrevious = { viewModel.previousPeriod() },
                onNext = { viewModel.nextPeriod() },
                onToday = { viewModel.goToToday() }
            )

            when (viewMode) {
                is CalendarViewMode.Year -> {
                    YearView(
                        year = selectedYear,
                        events = eventsByYear,
                        onDateSelected = { y, m, d ->
                            viewModel.setDate(y, m, d)
                            viewModel.setViewMode(CalendarViewMode.Month)
                        }
                    )
                }
                is CalendarViewMode.Month -> {
                    MonthView(
                        year = selectedYear,
                        month = selectedMonth,
                        selectedDay = selectedDay,
                        events = eventsByMonth,
                        onDateSelected = { y, m, d ->
                            viewModel.setDate(y, m, d)
                        }
                    )
                    EventList(
                        events = eventsByDate,
                        onEventClick = onEditEvent
                    )
                }
                is CalendarViewMode.Week -> {
                    WeekView(
                        year = selectedYear,
                        month = selectedMonth,
                        day = selectedDay,
                        events = eventsByMonth,
                        onDateSelected = { y, m, d ->
                            viewModel.setDate(y, m, d)
                        }
                    )
                    EventList(
                        events = eventsByDate,
                        onEventClick = onEditEvent
                    )
                }
            }
        }
    }
}

@Composable
fun ViewModeSelector(
    viewMode: CalendarViewMode,
    onViewModeChange: (CalendarViewMode) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        ViewModeButton(
            text = "年视图",
            selected = viewMode is CalendarViewMode.Year,
            onClick = { onViewModeChange(CalendarViewMode.Year) }
        )
        ViewModeButton(
            text = "月视图",
            selected = viewMode is CalendarViewMode.Month,
            onClick = { onViewModeChange(CalendarViewMode.Month) }
        )
        ViewModeButton(
            text = "周视图",
            selected = viewMode is CalendarViewMode.Week,
            onClick = { onViewModeChange(CalendarViewMode.Week) }
        )
    }
}

@Composable
fun ViewModeButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    val textColor = if (selected) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(backgroundColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = 14.sp
        )
    }
}

@Composable
fun DateNavigation(
    viewMode: CalendarViewMode,
    year: Int,
    month: Int,
    day: Int,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onToday: () -> Unit
) {
    val title = when (viewMode) {
        is CalendarViewMode.Year -> "$year 年"
        is CalendarViewMode.Month -> "$year 年 ${DateUtils.getMonthName(month)}"
        is CalendarViewMode.Week -> {
            val weekDays = DateUtils.getWeekDays(year, month, day)
            val firstDay = weekDays.first()
            val lastDay = weekDays.last()
            "${firstDay.month + 1}月${firstDay.day}日 - ${lastDay.month + 1}月${lastDay.day}日"
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(onClick = onPrevious) {
            Icon(Icons.Default.ArrowBack, contentDescription = "上一页")
        }
        
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.size(8.dp))
            Text(
                text = "今天",
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .clickable(onClick = onToday)
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                fontSize = 12.sp
            )
        }
        
        IconButton(onClick = onNext) {
            Icon(Icons.Default.ArrowForward, contentDescription = "下一页")
        }
    }
}

@Composable
fun YearView(
    year: Int,
    events: List<ScheduleEvent>,
    onDateSelected: (Int, Int, Int) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        modifier = Modifier.padding(8.dp)
    ) {
        items(12) { monthIndex ->
            val month = monthIndex
            val eventsInMonth = events.filter { it.month == month }
            MiniMonthView(
                year = year,
                month = month,
                events = eventsInMonth,
                onDateSelected = { d -> onDateSelected(year, month, d) }
            )
        }
    }
}

@Composable
fun MiniMonthView(
    year: Int,
    month: Int,
    events: List<ScheduleEvent>,
    onDateSelected: (Int) -> Unit
) {
    val daysInMonth = DateUtils.getDaysInMonth(year, month)
    val firstDay = DateUtils.getFirstDayOfMonth(year, month)
    
    Card(
        modifier = Modifier.padding(4.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(8.dp)
        ) {
            Text(
                text = DateUtils.getMonthName(month),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Row(modifier = Modifier.fillMaxWidth()) {
                listOf("日", "一", "二", "三", "四", "五", "六").forEach { dayName ->
                    Text(
                        text = dayName,
                        modifier = Modifier.weight(1f),
                        fontSize = 10.sp,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            var dayCounter = 1
            for (week in 0 until 6) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    for (dayOfWeek in 1..7) {
                        val dayNumber = if ((week == 0 && dayOfWeek < firstDay) || dayCounter > daysInMonth) {
                            -1
                        } else {
                            dayCounter++
                        }
                        
                        val hasEvents = dayNumber > 0 && events.any { it.day == dayNumber }
                        
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .size(28.dp)
                                .then(
                                    if (dayNumber > 0) {
                                        Modifier.clickable { onDateSelected(dayNumber) }
                                    } else {
                                        Modifier
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (dayNumber > 0) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = dayNumber.toString(),
                                        fontSize = 10.sp,
                                        color = if (DateUtils.isToday(year, month, dayNumber)) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        },
                                        fontWeight = if (DateUtils.isToday(year, month, dayNumber)) {
                                            FontWeight.Bold
                                        } else {
                                            FontWeight.Normal
                                        }
                                    )
                                    if (hasEvents) {
                                        Box(
                                            modifier = Modifier
                                                .size(4.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.primary)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MonthView(
    year: Int,
    month: Int,
    selectedDay: Int,
    events: List<ScheduleEvent>,
    onDateSelected: (Int, Int, Int) -> Unit
) {
    val daysInMonth = DateUtils.getDaysInMonth(year, month)
    val firstDay = DateUtils.getFirstDayOfMonth(year, month)
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth()) {
                listOf("日", "一", "二", "三", "四", "五", "六").forEach { dayName ->
                    Text(
                        text = dayName,
                        modifier = Modifier.weight(1f),
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            var dayCounter = 1
            for (week in 0 until 6) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    for (dayOfWeek in 1..7) {
                        val dayNumber = if ((week == 0 && dayOfWeek < firstDay) || dayCounter > daysInMonth) {
                            -1
                        } else {
                            dayCounter++
                        }
                        
                        val isSelected = dayNumber == selectedDay
                        val isToday = dayNumber > 0 && DateUtils.isToday(year, month, dayNumber)
                        val eventsOnDay = events.filter { it.day == dayNumber }
                        
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(60.dp)
                                .then(
                                    if (dayNumber > 0) {
                                        Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                when {
                                                    isSelected -> MaterialTheme.colorScheme.primary
                                                    isToday -> MaterialTheme.colorScheme.primaryContainer
                                                    else -> Color.Transparent
                                                }
                                            )
                                            .clickable { onDateSelected(year, month, dayNumber) }
                                    } else {
                                        Modifier
                                    }
                                )
                                .padding(4.dp),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            if (dayNumber > 0) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = dayNumber.toString(),
                                        fontSize = 14.sp,
                                        color = when {
                                            isSelected -> MaterialTheme.colorScheme.onPrimary
                                            isToday -> MaterialTheme.colorScheme.primary
                                            else -> MaterialTheme.colorScheme.onSurface
                                        },
                                        fontWeight = if (isToday || isSelected) {
                                            FontWeight.Bold
                                        } else {
                                            FontWeight.Normal
                                        }
                                    )
                                    if (eventsOnDay.isNotEmpty()) {
                                        val displayEvents = eventsOnDay.take(2)
                                        displayEvents.forEach { event ->
                                            Text(
                                                text = event.title.take(6),
                                                fontSize = 8.sp,
                                                color = if (isSelected) {
                                                    MaterialTheme.colorScheme.onPrimary
                                                } else {
                                                    MaterialTheme.colorScheme.primary
                                                },
                                                maxLines = 1
                                            )
                                        }
                                        if (eventsOnDay.size > 2) {
                                            Text(
                                                text = "+${eventsOnDay.size - 2}",
                                                fontSize = 8.sp,
                                                color = if (isSelected) {
                                                    MaterialTheme.colorScheme.onPrimary
                                                } else {
                                                    MaterialTheme.colorScheme.onSurfaceVariant
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WeekView(
    year: Int,
    month: Int,
    day: Int,
    events: List<ScheduleEvent>,
    onDateSelected: (Int, Int, Int) -> Unit
) {
    val weekDays = DateUtils.getWeekDays(year, month, day)
    val today = Calendar.getInstance()
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        LazyRow(
            modifier = Modifier.padding(8.dp)
        ) {
            items(weekDays) { calendarDay ->
                val isToday = DateUtils.isToday(calendarDay.year, calendarDay.month, calendarDay.day)
                val isSelected = calendarDay.year == year && 
                                  calendarDay.month == month && 
                                  calendarDay.day == day
                val eventsOnDay = events.filter { 
                    it.year == calendarDay.year && 
                    it.month == calendarDay.month && 
                    it.day == calendarDay.day 
                }
                
                Column(
                    modifier = Modifier
                        .width(60.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            when {
                                isSelected -> MaterialTheme.colorScheme.primary
                                isToday -> MaterialTheme.colorScheme.primaryContainer
                                else -> Color.Transparent
                            }
                        )
                        .clickable { onDateSelected(calendarDay.year, calendarDay.month, calendarDay.day) }
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = DateUtils.getWeekDayName(calendarDay.dayOfWeek),
                        fontSize = 12.sp,
                        color = when {
                            isSelected -> MaterialTheme.colorScheme.onPrimary
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                    Text(
                        text = calendarDay.day.toString(),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = when {
                            isSelected -> MaterialTheme.colorScheme.onPrimary
                            isToday -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.onSurface
                        }
                    )
                    if (eventsOnDay.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.primary
                                    }
                                )
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EventList(
    events: List<ScheduleEvent>,
    onEventClick: (Long) -> Unit
) {
    Text(
        text = "今日事项",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
    )
    
    if (events.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "暂无事项",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(16.dp)
            )
        }
    } else {
        LazyColumn(
            modifier = Modifier.padding(horizontal = 8.dp)
        ) {
            items(events) { event ->
                EventItem(
                    event = event,
                    onClick = { onEventClick(event.id) }
                )
            }
        }
    }
}

@Composable
fun EventItem(
    event: ScheduleEvent,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (event.isPast()) {
                MaterialTheme.colorScheme.surfaceVariant
            } else {
                MaterialTheme.colorScheme.surface
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(4.dp, 40.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(
                        if (event.isPast()) {
                            MaterialTheme.colorScheme.outline
                        } else {
                            MaterialTheme.colorScheme.primary
                        }
                    )
            )
            
            Spacer(modifier = Modifier.size(12.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = event.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (event.isPast()) {
                        MaterialTheme.colorScheme.outline
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                )
                
                if (event.description.isNotEmpty()) {
                    Text(
                        text = event.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2
                    )
                }
                
                Text(
                    text = DateUtils.formatTime(event.hour, event.minute),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
