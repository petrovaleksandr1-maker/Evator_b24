package com.yourcompany.evotorb24.ui.schedule

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.switchMap
import com.yourcompany.evotorb24.data.db.AppDatabase
import com.yourcompany.evotorb24.data.db.entities.AppointmentEntity
import com.yourcompany.evotorb24.data.db.entities.ResourceEntity
import java.util.Calendar

class ScheduleViewModel(app: Application) : AndroidViewModel(app) {
    private val db = AppDatabase.getInstance(app)

    private val _selectedDate = MutableLiveData<Long>().apply {
        value = todayStart()
    }
    val selectedDate: LiveData<Long> = _selectedDate

    val resources: LiveData<List<ResourceEntity>> = db.resourceDao().getActive()

    val appointments: LiveData<List<AppointmentEntity>> = _selectedDate.switchMap { dayStart ->
        val dayEnd = dayStart + 24 * 60 * 60 * 1000L
        db.appointmentDao().getByDay(dayStart, dayEnd)
    }

    fun nextDay() {
        _selectedDate.value = (_selectedDate.value ?: todayStart()) + 86_400_000L
    }

    fun prevDay() {
        _selectedDate.value = (_selectedDate.value ?: todayStart()) - 86_400_000L
    }

    private fun todayStart(): Long {
        return Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
}
