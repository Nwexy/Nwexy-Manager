package com.example.myapplication.model

data class User(
    val id: Long = 0,
    val username: String,
    val passwordHash: String,
    val salt: String
)
