package com.memorra.di

import android.content.Context
import androidx.room.Room
import com.memorra.data.local.AppDatabase
import com.memorra.data.local.dao.CapsuleDao
import com.memorra.data.local.dao.MemoryDao
import com.memorra.data.local.dao.UserDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext ctx: Context): AppDatabase =
        Room.databaseBuilder(ctx, AppDatabase::class.java, "memorra.db")
            .addMigrations(AppDatabase.MIGRATION_1_2, AppDatabase.MIGRATION_2_3)
            .build()

    @Provides
    fun provideMemoryDao(db: AppDatabase): MemoryDao = db.memoryDao()

    @Provides
    fun provideCapsuleDao(db: AppDatabase): CapsuleDao = db.capsuleDao()

    @Provides
    fun provideUserDao(db: AppDatabase): UserDao = db.userDao()
}
