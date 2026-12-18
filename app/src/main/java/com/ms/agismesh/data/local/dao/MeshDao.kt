package com.ms.agismesh.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.ms.agismesh.data.local.entity.ContactEntity
import com.ms.agismesh.data.local.entity.MessageEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MeshDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContact(contact: ContactEntity)

    @Query("SELECT * FROM contacts WHERE contactId = :id")
    suspend fun getContactById(id: String): ContactEntity?

    @Query("SELECT * FROM contacts")
    fun getAllContacts(): Flow<List<ContactEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMessage(message: MessageEntity)

    // Flow emits automatically whenever the table changes
    @Query("SELECT * FROM messages WHERE contactId = :contactId ORDER BY timestamp ASC")
    fun getMessagesForContact(contactId: String): Flow<List<MessageEntity>>

    // Inside com.ms.agismesh.data.local.dao.MeshDao

    @Query("UPDATE messages SET status = :newStatus WHERE messageId = :messageId")
    suspend fun updateMessageStatus(messageId: String, newStatus: Int)
}