package com.example.schedulemanager

import android.app.Application
import com.example.schedulemanager.data.database.ScheduleDatabase
import com.example.schedulemanager.data.repository.ScheduleRepository
import com.example.schedulemanager.ui.viewmodel.ScheduleViewModelFactory

class ScheduleApp : Application() {
    val database by lazy { ScheduleDatabase.getDatabase(this) }
    val repository by lazy { ScheduleRepository(database.scheduleDao()) }
    val viewModelFactory by lazy { ScheduleViewModelFactory(repository) }
}
