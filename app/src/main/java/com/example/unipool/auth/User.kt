package com.example.unipool.auth

import kotlinx.serialization.Serializable

@Serializable
data class User(
    val id: Int = 0,
    val email: String,
    val name: String,
    val phoneNumber: String,
    val role: String
)

enum class Role {
    RIDER,
    DRIVER
}