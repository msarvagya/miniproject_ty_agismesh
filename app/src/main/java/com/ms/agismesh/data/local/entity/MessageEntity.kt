package com.ms.agismesh.data.local.entity


import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.ms.agismesh.domain.model.Message

@Entity(
    tableName = "messages",
    foreignKeys = [
        ForeignKey(
            entity = ContactEntity::class,
            parentColumns = ["contactId"],
            childColumns = ["contactId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["contactId"])] // Required by Room to prevent table scans on FKs
)
data class MessageEntity(
    @PrimaryKey val messageId: String,
    val contactId: String,
    val content: String,
    val timestamp: Long,
    val isSender: Boolean,
    val status: Int
) {
    fun toDomainModel(): Message {
        return Message(messageId, contactId, content, timestamp, isSender, status)
    }
}