package com.ms.agismesh.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.ms.agismesh.data.local.entity.ContactEntity
import com.ms.agismesh.data.local.entity.MessageEntity
import com.ms.agismesh.data.local.dao.MeshDao

@Database(
    entities = [ContactEntity::class, MessageEntity::class],
    version = 1,
    exportSchema = false
)
abstract class MeshDatabase : RoomDatabase() {
    abstract fun meshDao(): MeshDao
}