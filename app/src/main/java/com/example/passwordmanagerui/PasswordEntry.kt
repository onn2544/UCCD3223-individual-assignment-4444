package com.example.passwordmanagerui

data class PasswordEntry(
    val id: Long,
    val site: String,
    val username: String,
    val password: String,
    val extraPin: String?,
    val question: String?,
    val answer: String?,
    var showDetails: Boolean = false
)