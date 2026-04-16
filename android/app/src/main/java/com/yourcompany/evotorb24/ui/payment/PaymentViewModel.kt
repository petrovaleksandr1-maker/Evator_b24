package com.yourcompany.evotorb24.ui.payment

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.yourcompany.evotorb24.data.db.AppDatabase
import com.yourcompany.evotorb24.data.db.entities.AppointmentEntity
import com.yourcompany.evotorb24.data.db.entities.ClientEntity
import com.yourcompany.evotorb24.data.db.entities.ServiceEntity
import kotlinx.coroutines.launch

class PaymentViewModel(app: Application) : AndroidViewModel(app) {
    private val db = AppDatabase.getInstance(app)

    private val _appointment = MutableLiveData<AppointmentEntity?>()
    val appointment: LiveData<AppointmentEntity?> = _appointment

    private val _client = MutableLiveData<ClientEntity?>()
    val client: LiveData<ClientEntity?> = _client

    private val _service = MutableLiveData<ServiceEntity?>()
    val service: LiveData<ServiceEntity?> = _service

    private val _paymentDone = MutableLiveData<Boolean>()
    val paymentDone: LiveData<Boolean> = _paymentDone

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    fun load(appointmentId: Long) {
        viewModelScope.launch {
            val appt = db.appointmentDao().getById(appointmentId)
            _appointment.postValue(appt)
            appt?.let {
                _client.postValue(db.clientDao().getById(it.clientId))
                _service.postValue(db.serviceDao().getById(it.serviceId))
            }
        }
    }

    fun markPaid(appointmentId: Long, receiptId: String) {
        viewModelScope.launch {
            db.appointmentDao().updatePayment(appointmentId, "paid", receiptId)
            _paymentDone.postValue(true)
        }
    }
}
