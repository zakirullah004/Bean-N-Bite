package com.example.beannbite.model

data class AppSettings(
    /** null = follow the phone's setting until the user picks one. */
    val isDarkTheme: Boolean? = null,
    val notificationsEnabled: Boolean = false
)
