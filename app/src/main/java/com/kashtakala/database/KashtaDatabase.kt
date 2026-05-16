package com.kashtakala.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        FavoriteDesignEntity::class,
        QuoteEntity::class,
        PortfolioProjectEntity::class,
        PortfolioPhotoEntity::class,
    ],
    version = 1,
)
abstract class KashtaDatabase : RoomDatabase() {
    abstract fun favoriteDao(): FavoriteDao

    abstract fun quoteDao(): QuoteDao

    abstract fun portfolioDao(): PortfolioDao

    companion object {
        fun build(context: Context): KashtaDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                KashtaDatabase::class.java,
                "kashta_kala.db",
            ).fallbackToDestructiveMigration()
                .build()
    }
}
