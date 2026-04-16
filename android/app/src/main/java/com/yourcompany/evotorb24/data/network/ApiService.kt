package com.yourcompany.evotorb24.data.network

import com.yourcompany.evotorb24.data.network.models.*
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*

interface ApiService {
    @GET("api/clients")
    suspend fun getClients(): List<ClientDto>

    @POST("api/clients")
    suspend fun createClient(@Body client: ClientDto): ClientDto

    @PUT("api/clients/{id}")
    suspend fun updateClient(@Path("id") id: Long, @Body client: ClientDto): ClientDto

    @GET("api/resources")
    suspend fun getResources(): List<ResourceDto>

    @GET("api/services")
    suspend fun getServices(): List<ServiceDto>

    @GET("api/appointments")
    suspend fun getAppointments(): List<AppointmentDto>

    @POST("api/appointments")
    suspend fun createAppointment(@Body appointment: AppointmentDto): AppointmentDto

    @PUT("api/appointments/{id}")
    suspend fun updateAppointment(@Path("id") id: Long, @Body appointment: AppointmentDto): AppointmentDto

    @POST("api/sync")
    suspend fun sync(@Body request: SyncRequest): SyncResponse

    /** Получить изменения из Б24, произошедшие после [since] (Unix timestamp мс) */
    @GET("api/webhook/b24/changes")
    suspend fun getB24Changes(@Query("since") since: Long): B24ChangesResponse

    companion object {
        fun create(baseUrl: String): ApiService {
            val logging = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            }
            val client = OkHttpClient.Builder()
                .addInterceptor(logging)
                .build()

            return Retrofit.Builder()
                .baseUrl(baseUrl)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(ApiService::class.java)
        }
    }
}
