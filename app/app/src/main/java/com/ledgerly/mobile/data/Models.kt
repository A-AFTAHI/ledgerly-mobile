package com.ledgerly.mobile.data

data class LoginRequest(val email: String, val password: String)

data class LoginResponse(
    val token: String,
    val refreshToken: String,
    val user: User,
)

data class User(
    val id: String,
    val email: String,
    val name: String,
    val orgName: String,
)

data class Invoice(
    val id: String,
    val number: String,
    val customer: String,
    val status: String,
    val total: String,
    val currency: String,
    val dueDate: String,
)

data class Expense(
    val id: String,
    val merchant: String,
    val category: String,
    val amount: String,
    val currency: String,
    val status: String,
    val date: String,
)

data class Notification(
    val id: String,
    val title: String,
    val body: String,
    val read: Boolean,
    val createdAt: String,
)

data class ListResponse<T>(val items: List<T>)
