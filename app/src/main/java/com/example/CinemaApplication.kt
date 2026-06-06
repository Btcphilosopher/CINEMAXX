package com.example

import android.app.Application
import androidx.room.Room
import com.example.data.local.AppDatabase
import com.example.data.repository.CinemaRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class CinemaApplication : Application() {
    lateinit var database: AppDatabase
    lateinit var repository: CinemaRepository

    override fun onCreate() {
        super.onCreate()
        database = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "cinemaxx_database"
        ).fallbackToDestructiveMigration()
         .build()

        repository = CinemaRepository(
            database.movieDao(),
            database.bookingDao(),
            database.loyaltyDao(),
            database.orderDao()
        )

        // Seed mock data
        CoroutineScope(Dispatchers.IO).launch {
            repository.seedDataIfEmpty()
        }
    }
}
