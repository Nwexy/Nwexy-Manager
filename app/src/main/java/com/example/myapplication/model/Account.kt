package com.example.myapplication.model

data class Account(
    val id: Long = 0,
    val userId: Long,
    val siteName: String,
    val username: String,
    val encryptedPassword: String
)
