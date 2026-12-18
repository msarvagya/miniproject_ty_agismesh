package com.ms.agismesh.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.ms.agismesh.domain.repository.IdentityManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

import com.ms.agismesh.util.CryptoManager

// Extension property to ensure a single instance of DataStore is created
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "node_identity_prefs")

class IdentityManagerImpl(private val context: Context) : IdentityManager {

    private object PreferencesKeys {
        val NODE_ID = stringPreferencesKey("local_node_id")
        val NODE_KEY = stringPreferencesKey("local_node_key")
    }

    override val localNodeId: Flow<String> = context.dataStore.data
        .map { preferences ->
            val existingId = preferences[PreferencesKeys.NODE_ID]
            if (existingId != null) {
                existingId
            } else {
                // First launch: Generate, persist, and return the new UUID
                val newId = UUID.randomUUID().toString()
                context.dataStore.edit { mutablePrefs ->
                    mutablePrefs[PreferencesKeys.NODE_ID] = newId
                }
                newId
            }
        }

    override val localNodeKey: Flow<String> = context.dataStore.data
        .map { preferences ->
            val existingKey = preferences[PreferencesKeys.NODE_KEY]
            if (existingKey != null) {
                existingKey
            } else {
                // First launch: Generate, persist, and return the new AES key (Base64)
                val newKey = CryptoManager.keyToBase64(CryptoManager.generateNewKey())
                context.dataStore.edit { mutablePrefs ->
                    mutablePrefs[PreferencesKeys.NODE_KEY] = newKey
                }
                newKey
            }
        }
}