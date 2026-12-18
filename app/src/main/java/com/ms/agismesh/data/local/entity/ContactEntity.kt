package com.ms.agismesh.data.local.entity


import androidx.room.Entity
import androidx.room.PrimaryKey
import com.ms.agismesh.domain.model.Contact

@Entity(tableName = "contacts")
data class ContactEntity(
    @PrimaryKey val contactId: String,
    val displayName: String,
    val publicKey: String,
    val lastSeen: Long
) {
    fun toDomainModel(): Contact {
        return Contact(contactId, displayName, publicKey, lastSeen)
    }
}