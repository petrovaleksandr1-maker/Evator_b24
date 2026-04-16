package com.yourcompany.evotorb24.data.network.models

data class ClientDto(
    val id: Long = 0,
    val name: String,
    val phone: String,
    val email: String = "",
    val b24ContactId: String = ""
)

data class ResourceDto(
    val id: Long = 0,
    val name: String,
    val type: String,
    val b24UserId: String = "",
    val isActive: Boolean = true,
    val workStart: String = "09:00",
    val workEnd: String = "18:00"
)

data class ServiceDto(
    val id: Long = 0,
    val name: String,
    val durationMinutes: Int,
    val price: Double,
    val b24ProductId: String = "",
    val isActive: Boolean = true
)

data class AppointmentDto(
    val id: Long = 0,
    val clientId: Long,
    val resourceId: Long,
    val serviceId: Long,
    val startTime: Long,
    val endTime: Long,
    val status: String = "pending",
    val paymentStatus: String = "unpaid",
    val totalAmount: Double,
    val b24DealId: String = "",
    val notes: String = ""
)

data class SyncRequest(
    val appointments: List<AppointmentDto>,
    val clients: List<ClientDto>
)

data class SyncResponse(
    val appointments: List<AppointmentDto>,
    val clients: List<ClientDto>,
    val resources: List<ResourceDto>,
    val services: List<ServiceDto>
)

/** Одно изменение из очереди вебхуков Б24 */
data class B24ChangeDto(
    val id: Long,
    val timestamp: Long,
    val event: String,        // ONCRMDEALUPDATE, ONCRMCONTACTADD, etc.
    val entityType: String,   // deal | contact | product
    val entityId: String,
    val data: Map<String, Any> = emptyMap()
)

data class B24ChangesResponse(
    val changes: List<B24ChangeDto>,
    val serverTime: Long
)
