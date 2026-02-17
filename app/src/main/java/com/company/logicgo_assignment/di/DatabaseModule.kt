package com.company.logicgo_assignment.di

import android.content.Context
import androidx.room.Room
import com.company.logicgo_assignment.room.AppDatabase
import com.company.logicgo_assignment.room.CategoryLimitDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import jakarta.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "app_db"
        ).build()
    }

    @Provides
    @Singleton
    fun provideCategoryLimitDao(db: AppDatabase): CategoryLimitDao {
        return db.categoryLimitDao()
    }
}