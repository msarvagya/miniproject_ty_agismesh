package com.ms.agismesh.ui.contacts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ms.agismesh.domain.model.Contact
import com.ms.agismesh.domain.repository.IdentityManager
import com.ms.agismesh.domain.repository.MeshRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ContactsViewModel @Inject constructor(
    private val repository: MeshRepository,
    identityManager: IdentityManager
) : ViewModel() {

    private val _myLocalNodeId = MutableStateFlow("")
    val myLocalNodeId: StateFlow<String> = _myLocalNodeId.asStateFlow()

    private val _myLocalNodeKey = MutableStateFlow("")
    val myLocalNodeKey: StateFlow<String> = _myLocalNodeKey.asStateFlow()

    val contacts: Flow<List<Contact>> = repository.getAllContacts()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            identityManager.localNodeId.collect { id ->
                _myLocalNodeId.value = id
            }
        }
        viewModelScope.launch(Dispatchers.IO) {
            identityManager.localNodeKey.collect { key ->
                _myLocalNodeKey.value = key
            }
        }
    }

    fun handleScannedData(rawQrData: String, onComplete: () -> Unit) {
        val currentId = _myLocalNodeId.value
        viewModelScope.launch(Dispatchers.IO) {
            val parts = rawQrData.split("||")
            if (parts.size == 2) {
                val contactId = parts[0]
                val publicKey = parts[1] // The base64 AES key
                // Prevent the user from scanning their own QR code
                if (contactId.isNotBlank() && contactId != currentId) {
                    val newContact = Contact(
                        contactId = contactId,
                        displayName = "Node ${contactId.take(4)}",
                        publicKey = publicKey,
                        lastSeen = System.currentTimeMillis()
                    )
                    repository.saveContact(newContact)
                }
            }
            kotlinx.coroutines.withContext(Dispatchers.Main) {
                onComplete()
            }
        }
    }
}