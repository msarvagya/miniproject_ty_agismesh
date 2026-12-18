package com.ms.agismesh.domain.model

data class Message(
    val messageId: String,
    val contactId: String,
    val content: String, // The SMAZ-compressed or encrypted payload
    val timestamp: Long,
    val isSender: Boolean,
    val status: Int // 0 = Pending, 1 = Sent, 2 = Failed
)