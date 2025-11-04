package com.example.navigationjet.model

data class User(
    val id: String,
    val name: String,
    val email: String
)

val sampleUsers = listOf(
    User("101", "María López", "maria.l@ejemplo.com"),
    User("102", "Juan Pérez", "juan.p@ejemplo.com"),
    User("103", "Ana García", "ana.g@ejemplo.com")
)