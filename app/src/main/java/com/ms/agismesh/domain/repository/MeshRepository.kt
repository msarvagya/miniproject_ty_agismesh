package com.ms.agismesh.domain.repository

import com.ms.agismesh.domain.model.Contact
import com.ms.agismesh.domain.model.Message
import kotlinx.coroutines.flow.Flow

interface MeshRepository {
    fun getAllContacts(): Flow<List<Contact>>
    fun getMessagesForContact(contactId: String): Flow<List<Message>>
    suspend fun saveContact(contact: Contact)
    suspend fun saveMessage(message: Message)
}