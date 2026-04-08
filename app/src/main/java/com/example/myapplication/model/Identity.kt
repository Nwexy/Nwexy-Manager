package com.example.myapplication.model

data class Identity(
    val id: Long = 0,
    val userId: Long,
    val firstName: String,
    val lastName: String,
    val tcNo: String,
    val birthDate: String,
    val serialNo: String
)
