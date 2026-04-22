package com.example.schedulemanager.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.schedulemanager.data.entity.ScheduleEvent
import kotlinx.coroutines.flow.Flow

@Dao
interface ScheduleDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: ScheduleEvent): Long

    @Update
    suspend fun updateEvent(event: ScheduleEvent)

    @Delete
    suspend fun deleteEvent(event: ScheduleEvent)

    @Query("SELECT * FROM schedule_events WHERE id = :eventId")
    suspend fun getEventById(eventId: Long): ScheduleEvent?

    @Query("SELECT * FROM schedule_events WHERE year = :year AND month = :month AND day = :day ORDER BY hour, minute")
    fun getEventsByDate(year: Int, month: Int, day: Int): Flow<List<ScheduleEvent>>

    @Query("SELECT * FROM schedule_events WHERE year = :year AND month = :month ORDER BY day, hour, minute")
    fun getEventsByMonth(year: Int, month: Int): Flow<List<ScheduleEvent>>

    @Query("SELECT * FROM schedule_events WHERE year = :year ORDER BY month, day, hour, minute")
    fun getEventsByYear(year: Int): Flow<List<ScheduleEvent>>

    @Query("SELECT * FROM schedule_events WHERE title LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%' ORDER BY year, month, day, hour, minute")
    fun searchEvents(query: String): Flow<List<ScheduleEvent>>

    @Query("SELECT * FROM schedule_events ORDER BY year DESC, month DESC, day DESC, hour DESC, minute DESC")
    fun getAllEvents(): Flow<List<ScheduleEvent>>
}
