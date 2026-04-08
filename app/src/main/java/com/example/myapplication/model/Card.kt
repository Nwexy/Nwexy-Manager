package com.example.myapplication.model

data class Card(
    val id: Long = 0,
    val userId: Long,
    val cardName: String,
    val encryptedCardNumber: String,
    val encryptedExpiry: String,
    val encryptedCvv: String
)
