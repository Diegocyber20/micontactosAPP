package com.example.micontactosapp.model

import java.util.UUID

data class Contact(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val phone: String,
    val email: String,
    val address: String,
    val isFavorite: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
