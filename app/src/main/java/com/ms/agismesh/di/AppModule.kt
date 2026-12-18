package com.ms.agismesh.di

import android.content.Context
import androidx.room.Room
import com.ms.agismesh.data.ble.BleClientManager
import com.ms.agismesh.data.ble.BleServerManager
import com.ms.agismesh.data.local.MeshDatabase
import com.ms.agismesh.data.local.dao.MeshDao
import com.ms.agismesh.data.repository.MeshRepositoryImpl
import com.ms.agismesh.domain.repository.MeshRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import com.ms.agismesh.domain.repository.IdentityManager
import com.ms.agismesh.data.local.datastore.IdentityManagerImpl

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideMeshDatabase(@ApplicationContext context: Context): MeshDatabase {
        return Room.databaseBuilder(
            context,
            MeshDatabase::class.java,
            "agismesh_local_db"
        ).fallbackToDestructiveMigration() // Useful for prototyping schema changes
            .build()
    }

    @Provides
    @Singleton
    fun provideMeshDao(database: MeshDatabase): MeshDao {
        return database.meshDao()
    }


    @Provides
    @Singleton
    fun provideBleServerManager(@ApplicationContext context: Context): BleServerManager {
        return BleServerManager(context)
    }

    @Provides
    @Singleton
    fun provideBleClientManager(@ApplicationContext context: Context): BleClientManager {
        return BleClientManager(context)
    }

    @Provides
    @Singleton
    fun provideIdentityManager(@ApplicationContext context: Context): IdentityManager {
        return IdentityManagerImpl(context)
    }

    @Provides
    @Singleton
    fun provideMeshRepository(
        dao: MeshDao,
        bleClientManager: BleClientManager,
        bleServerManager: BleServerManager,
        identityManager: IdentityManager
    ): MeshRepository {
        return MeshRepositoryImpl(dao, bleClientManager, bleServerManager, identityManager)
    }
}