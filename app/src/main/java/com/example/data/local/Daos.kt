package com.example.data.local

import androidx.room.*
import com.example.data.model.BookingEntity
import com.example.data.model.LoyaltyEntity
import com.example.data.model.MovieEntity
import com.example.data.model.OrderItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MovieDao {
    @Query("SELECT * FROM movies")
    fun getMovies(): Flow<List<MovieEntity>>

    @Query("SELECT * FROM movies WHERE id = :id")
    suspend fun getMovieById(id: String): MovieEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMovies(movies: List<MovieEntity>)

    @Query("DELETE FROM movies")
    suspend fun deleteMovies()
}

@Dao
interface BookingDao {
    @Query("SELECT * FROM bookings ORDER BY bookingTime DESC")
    fun getBookings(): Flow<List<BookingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooking(booking: BookingEntity)

    @Query("DELETE FROM bookings WHERE bookingId = :bookingId")
    suspend fun deleteBooking(bookingId: String)
}

@Dao
interface LoyaltyDao {
    @Query("SELECT * FROM loyalty LIMIT 1")
    fun getLoyaltyProfile(): Flow<LoyaltyEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLoyaltyProfile(profile: LoyaltyEntity)

    @Query("UPDATE loyalty SET currentPoints = :points WHERE userId = :id")
    suspend fun updatePoints(points: Int, id: String)
}

@Dao
interface OrderDao {
    @Query("SELECT * FROM orders")
    fun getOrders(): Flow<List<OrderItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OrderItemEntity)

    @Query("UPDATE orders SET status = :status WHERE itemId = :orderId")
    suspend fun updateOrderStatus(orderId: String, status: String)

    @Query("DELETE FROM orders WHERE itemId = :orderId")
    suspend fun deleteOrder(orderId: String)

    @Query("DELETE FROM orders")
    suspend fun clearOrders()
}
