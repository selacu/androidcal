package com.example.schedulemanager.data.repository

import com.example.schedulemanager.data.dao.ScheduleDao
import com.example.schedulemanager.data.entity.ScheduleEvent
import kotlinx.coroutines.flow.Flow

class ScheduleRepository(private val scheduleDao: ScheduleDao) {

    suspend fun insertEvent(event: ScheduleEvent): Long {
        return scheduleDao.insertEvent(event)
    }

    suspend fun updateEvent(event: ScheduleEvent) {
        scheduleDao.updateEvent(event)
    }

    suspend fun deleteEvent(event: ScheduleEvent) {
        scheduleDao.deleteEvent(event)
    }

    suspend fun getEventById(eventId: Long): ScheduleEvent? {
        return scheduleDao.getEventById(eventId)
    }

    fun getEventsByDate(year: Int, month: Int, day: Int): Flow<List<ScheduleEvent>> {
        return scheduleDao.getEventsByDate(year, month, day)
    }

    fun getEventsByMonth(year: Int, month: Int): Flow<List<ScheduleEvent>> {
        return scheduleDao.getEventsByMonth(year, month)
    }

    fun getEventsByYear(year: Int): Flow<List<ScheduleEvent>> {
        return scheduleDao.getEventsByYear(year)
    }

    fun searchEvents(query: String): Flow<List<ScheduleEvent>> {
        return scheduleDao.searchEvents(query)
    }

    fun getAllEvents(): Flow<List<ScheduleEvent>> {
        return scheduleDao.getAllEvents()
    }
}
