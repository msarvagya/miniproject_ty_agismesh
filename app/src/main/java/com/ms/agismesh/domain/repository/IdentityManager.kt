package com.ms.agismesh.domain.repository

import kotlinx.coroutines.flow.Flow

interface IdentityManager {
    val localNodeId: Flow<String>
    val localNodeKey: Flow<String>
}