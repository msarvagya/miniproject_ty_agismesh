package com.ms.agismesh.domain.model

data class Contact(
    val contactId: String, // Serves as the unique routing ID
    val displayName: String,
    val publicKey: String, // Critical for hybrid AES-256-GCM encryption later
    val lastSeen: Long
)