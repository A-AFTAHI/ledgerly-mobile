package com.ledgerly.mobile.data

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface ApiService {
    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): LoginResponse

    @GET("me")
    suspend fun me(): User

    @GET("invoices")
    suspend fun invoices(): ListResponse<Invoice>

    @GET("invoices/{id}")
    suspend fun invoice(@Path("id") id: String): Invoice

    @GET("expenses")
    suspend fun expenses(): ListResponse<Expense>

    @GET("notifications")
    suspend fun notifications(): ListResponse<Notification>
}
