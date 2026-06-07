package com.viper.browser.di

import android.content.Context
import androidx.room.Room
import com.viper.browser.data.BookmarkDao
import com.viper.browser.data.DownloadDao
import com.viper.browser.data.HistoryDao
import com.viper.browser.data.ViperDatabase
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
    fun provideDatabase(@ApplicationContext context: Context): ViperDatabase {
        return Room.databaseBuilder(
            context,
            ViperDatabase::class.java,
            ViperDatabase.DATABASE_NAME
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    fun provideHistoryDao(db: ViperDatabase): HistoryDao = db.historyDao()

    @Provides
    fun provideDownloadDao(db: ViperDatabase): DownloadDao = db.downloadDao()

    @Provides
    fun provideBookmarkDao(db: ViperDatabase): BookmarkDao = db.bookmarkDao()
}
