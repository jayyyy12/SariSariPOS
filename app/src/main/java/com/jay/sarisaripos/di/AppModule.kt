package com.jay.sarisaripos.di

import android.content.Context
import androidx.room.Room
import com.jay.sarisaripos.data.local.AppDatabase
import com.jay.sarisaripos.data.local.ProductDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides @Singleton
    fun database(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "sarisari.db").build()

    @Provides
    fun productDao(db: AppDatabase): ProductDao = db.productDao()
}
