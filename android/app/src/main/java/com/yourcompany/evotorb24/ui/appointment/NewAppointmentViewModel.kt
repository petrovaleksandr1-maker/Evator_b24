package com.yourcompany.evotorb24.ui.appointment

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.yourcompany.evotorb24.data.db.AppDatabase
import com.yourcompany.evotorb24.data.db.entities.*
import kotlinx.coroutines.launch

class NewAppointmentViewModel(app: Application) : AndroidViewModel(app) {
    private val db = AppDatabase.getInstance(app)

    val resources: LiveData<List<ResourceEntity>> = db.resourceDao().getActive()
    val services: LiveData<List<ServiceEntity>> = db.serviceDao().getActive()

    private val _selectedClient = MutableLiveData<ClientEntity?>()
    val selectedClient: LiveData<ClientEntity?> = _selectedClient

    private val _selectedResource = MutableLiveData<ResourceEntity?>()
    val selectedResource: LiveData<ResourceEntity?> = _selectedResource

    private val _selectedService = MutableLiveData<ServiceEntity?>()
    val selectedService: LiveData<ServiceEntity?> = _selectedService

    private val _startTime = MutableLiveData<Long>()
    val startTime: LiveData<Long> = _startTime

    private val _saved = MutableLiveData<Long>() // id сохранённой записи
    val saved: LiveData<Long> = _saved

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    fun setClient(client: ClientEntity) { _selectedClient.value = client }
    fun setResource(resource: ResourceEntity) { _selectedResource.value = resource }
    fun setService(service: ServiceEntity) { _selectedService.value = service }
    fun setStartTime(ts: Long) { _startTime.value = ts }

    fun searchClients(query: String, callback: (List<ClientEntity>) -> Unit) {
        viewModelScope.launch {
            callback(db.clientDao().search(query))
        }
    }

    fun save(notes: String = "") {
        val client = _selectedClient.value ?: return _error.postValue("Выберите клиента")
        val resource = _selectedResource.value ?: return _error.postValue("Выберите ресурс")
        val service = _selectedService.value ?: return _error.postValue("Выберите услугу")
        val start = _startTime.value ?: return _error.postValue("Укажите время")

        viewModelScope.launch {
            val end = start + service.durationMinutes * 60_000L
            val overlap = db.appointmentDao().countOverlapping(resource.id, start, end)
            if (overlap > 0) {
                _error.postValue("Это время уже занято")
                return@launch
            }
            val id = db.appointmentDao().insert(
                AppointmentEntity(
                    clientId = client.id,
                    resourceId = resource.id,
                    serviceId = service.id,
                    startTime = start,
                    endTime = end,
                    totalAmount = service.price,
                    notes = notes
                )
            )
            _saved.postValue(id)
        }
    }
}
