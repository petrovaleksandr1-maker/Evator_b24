package com.yourcompany.evotorb24.data.network

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.yourcompany.evotorb24.data.db.AppDatabase
import com.yourcompany.evotorb24.data.db.entities.*
import com.yourcompany.evotorb24.data.network.models.*

class SyncRepository(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("settings", Context.MODE_PRIVATE)
    private val db = AppDatabase.getInstance(context)

    private val api: ApiService by lazy {
        val url = prefs.getString("backend_url", "http://localhost:3000/") ?: "http://localhost:3000/"
        ApiService.create(url)
    }

    /** Полная синхронизация: отправляем несинхронизированные данные + получаем актуальные из Б24 */
    suspend fun syncAll() {
        val unsyncedAppointments = db.appointmentDao().getUnsynced().map { it.toDto() }
        val unsyncedClients = db.clientDao().getUnsynced().map { it.toDto() }

        val response = api.sync(SyncRequest(unsyncedAppointments, unsyncedClients))

        db.resourceDao().insertAll(response.resources.map { it.toEntity() })
        db.serviceDao().insertAll(response.services.map { it.toEntity() })

        response.clients.forEach { dto ->
            val existing = db.clientDao().getByB24Id(dto.b24ContactId)
            if (existing != null) {
                db.clientDao().update(existing.copy(b24ContactId = dto.b24ContactId, isSynced = true))
            } else {
                db.clientDao().insert(dto.toEntity().copy(isSynced = true))
            }
        }

        response.appointments.forEach { dto ->
            val existing = db.appointmentDao().getById(dto.id)
            if (existing != null) {
                db.appointmentDao().update(existing.copy(b24DealId = dto.b24DealId, isSynced = true))
            }
        }
    }

    /**
     * Получает изменения из Б24 (через очередь вебхуков на backend),
     * произошедшие после последнего опроса, и применяет их к локальной БД.
     */
    suspend fun fetchB24Changes() {
        val since = prefs.getLong("last_b24_poll", 0L)
        val result = runCatching { api.getB24Changes(since) }
        val response = result.getOrElse {
            Log.w("SyncRepository", "fetchB24Changes failed: ${it.message}")
            return
        }

        response.changes.forEach { change ->
            when (change.entityType) {
                "deal" -> applyDealChange(change)
                "contact" -> applyContactChange(change)
                else -> Unit
            }
        }

        // Сохраняем время последнего успешного опроса
        prefs.edit().putLong("last_b24_poll", response.serverTime).apply()
        Log.d("SyncRepository", "Applied ${response.changes.size} B24 changes")
    }

    private suspend fun applyDealChange(change: B24ChangeDto) {
        val dealId = change.entityId.ifBlank { return }
        val appt = db.appointmentDao().getByB24DealId(dealId) ?: return

        // Маппинг стадий Б24 → статус записи
        val stageId = (change.data["STAGE_ID"] as? String) ?: return
        val newStatus = when (stageId) {
            "WON"  -> "completed"
            "LOSE" -> "cancelled"
            else   -> return
        }
        db.appointmentDao().update(appt.copy(status = newStatus, isSynced = true))
        Log.d("SyncRepository", "Deal $dealId → appointment ${appt.id} status=$newStatus")
    }

    private suspend fun applyContactChange(change: B24ChangeDto) {
        val contactId = change.entityId.ifBlank { return }
        val client = db.clientDao().getByB24Id(contactId) ?: return

        val name = (change.data["NAME"] as? String)?.let { first ->
            val last = (change.data["LAST_NAME"] as? String) ?: ""
            "$first $last".trim()
        } ?: return

        db.clientDao().update(client.copy(name = name, isSynced = true))
        Log.d("SyncRepository", "Contact $contactId → client ${client.id} name=$name")
    }
}

// Extension functions для маппинга
fun AppointmentEntity.toDto() = AppointmentDto(id, clientId, resourceId, serviceId,
    startTime, endTime, status, paymentStatus, totalAmount, b24DealId, notes)

fun ClientEntity.toDto() = ClientDto(id, name, phone, email, b24ContactId)

fun ClientDto.toEntity() = ClientEntity(id, name, phone, email, b24ContactId)

fun ResourceDto.toEntity() = ResourceEntity(0, name, type, b24UserId, isActive, workStart, workEnd)

fun ServiceDto.toEntity() = ServiceEntity(0, name, durationMinutes, price, b24ProductId, isActive)
