package com.ms.agismesh.data.repository

import com.ms.agismesh.data.ble.BleClientManager
import com.ms.agismesh.data.ble.BleServerManager
import com.ms.agismesh.data.local.dao.MeshDao
import com.ms.agismesh.data.local.entity.ContactEntity
import com.ms.agismesh.data.local.entity.MessageEntity
import com.ms.agismesh.domain.model.Contact
import com.ms.agismesh.domain.model.Message
import com.ms.agismesh.domain.repository.IdentityManager
import com.ms.agismesh.domain.repository.MeshRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

class MeshRepositoryImpl @Inject constructor(
    private val dao: MeshDao,
    private val bleClientManager: BleClientManager,
    private val bleServerManager: BleServerManager,
    private val identityManager: IdentityManager
) : MeshRepository {

    private val protocolDelimiter = "||"
    private var lastSentMessageId: String? = null

    init {
        CoroutineScope(Dispatchers.IO).launch {
            bleServerManager.incomingPayloads.collect { payload ->
                processIncomingPayload(payload)
            }
        }

        CoroutineScope(Dispatchers.IO).launch {
            bleClientManager.transmissionStatus.collect { isSuccess ->
                if (isSuccess && lastSentMessageId != null) {
                    dao.updateMessageStatus(lastSentMessageId!!, 1) // 1 = Sent
                    lastSentMessageId = null
                } else if (!isSuccess && lastSentMessageId != null) {
                    dao.updateMessageStatus(lastSentMessageId!!, 2) // 2 = Failed
                    lastSentMessageId = null
                }
            }
        }
    }

    override fun getAllContacts(): Flow<List<Contact>> {
        return dao.getAllContacts().map { entities -> entities.map { it.toDomainModel() } }
    }

    override fun getMessagesForContact(contactId: String): Flow<List<Message>> {
        return dao.getMessagesForContact(contactId).map { entities -> entities.map { it.toDomainModel() } }
    }

    override suspend fun saveContact(contact: Contact) {
        dao.insertContact(ContactEntity(contact.contactId, contact.displayName, contact.publicKey, contact.lastSeen))
    }

    override suspend fun saveMessage(message: Message) {
        dao.insertMessage(
            MessageEntity(message.messageId, message.contactId, message.content, message.timestamp, true, 0)
        )

        lastSentMessageId = message.messageId

        val contact = dao.getContactById(message.contactId)
        if (contact == null) return
        val secretKey = com.ms.agismesh.util.CryptoManager.base64ToKey(contact.publicKey)

        // Suspends execution until the DataStore safely emits the identity from disk
        val safeNodeId = identityManager.localNodeId.first()

        val headerBytes = "$safeNodeId$protocolDelimiter".toByteArray(Charsets.UTF_8)
        val smaz = com.ms.agismesh.util.Smaz()
        val compressedContent = smaz.compress(message.content)
        val encryptedContent = com.ms.agismesh.util.CryptoManager.encrypt(compressedContent, secretKey)
        
        val payload = ByteArray(headerBytes.size + encryptedContent.size)
        System.arraycopy(headerBytes, 0, payload, 0, headerBytes.size)
        System.arraycopy(encryptedContent, 0, payload, headerBytes.size, encryptedContent.size)

        bleClientManager.scanAndTransmit(payload)
    }

    private suspend fun processIncomingPayload(payload: ByteArray) {
        val delimiterBytes = protocolDelimiter.toByteArray(Charsets.UTF_8)
        val delimiterIndex = indexOf(payload, delimiterBytes)
        if (delimiterIndex == -1) return

        val senderIdBytes = payload.copyOfRange(0, delimiterIndex)
        val senderId = String(senderIdBytes, Charsets.UTF_8)

        val encryptedContentBytes = payload.copyOfRange(delimiterIndex + delimiterBytes.size, payload.size)
        val localKeyBase64 = identityManager.localNodeKey.first()
        val secretKey = com.ms.agismesh.util.CryptoManager.base64ToKey(localKeyBase64)

        val smaz = com.ms.agismesh.util.Smaz()
        val messageContent = try {
            val decryptedContentBytes = com.ms.agismesh.util.CryptoManager.decrypt(encryptedContentBytes, secretKey)
            smaz.decompress(decryptedContentBytes)
        } catch(_: Exception) {
            // fallback if it fails or isn't compressed
            String(encryptedContentBytes, Charsets.UTF_8)
        }

        val knownContact = dao.getContactById(senderId)
        if (knownContact != null) {
            val incomingMessage = MessageEntity(
                messageId = UUID.randomUUID().toString(),
                contactId = senderId,
                content = messageContent,
                timestamp = System.currentTimeMillis(),
                isSender = false,
                status = 1
            )
            dao.insertMessage(incomingMessage)
        }
    }

    private fun indexOf(array: ByteArray, target: ByteArray): Int {
        if (target.isEmpty()) return 0
        outer@ for (i in 0..array.size - target.size) {
            for (j in target.indices) {
                if (array[i + j] != target[j]) {
                    continue@outer
                }
            }
            return i
        }
        return -1
    }
}