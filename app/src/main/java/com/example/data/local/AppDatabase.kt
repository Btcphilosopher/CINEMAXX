package com.example.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.data.model.BookingEntity
import com.example.data.model.LoyaltyEntity
import com.example.data.model.MovieEntity
import com.example.data.model.OrderItemEntity

@Database(
    entities = [
        MovieEntity::class,
        BookingEntity::class,
        LoyaltyEntity::class,
        OrderItemEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun movieDao(): MovieDao
    abstract fun bookingDao(): BookingDao
    abstract fun loyaltyDao(): LoyaltyDao
    abstract fun orderDao(): OrderDao
}
