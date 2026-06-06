package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "movies")
data class MovieEntity(
    @PrimaryKey val id: String,
    val title: String,
    val synopsis: String,
    val rating: String,
    val runtime: String,
    val formats: List<String>,
    val posterUrl: String,
    val trailerUrl: String,
    val genres: List<String>,
    val backdropUrl: String,
    val cast: List<String>,
    val director: String,
    val releaseDate: String,
    val section: String, // "featured", "coming_soon", "trending"
    val popularity: Double
)

@Entity(tableName = "bookings")
data class BookingEntity(
    @PrimaryKey val bookingId: String,
    val movieId: String,
    val movieTitle: String,
    val moviePoster: String,
    val cinemaName: String,
    val showtime: String,
    val format: String,
    val seats: List<String>,
    val ticketType: String,
    val totalPrice: Double,
    val qrCodeData: String,
    val bookingTime: Long
)

@Entity(tableName = "loyalty")
data class LoyaltyEntity(
    @PrimaryKey val userId: String,
    val memberName: String,
    val membershipTier: String, // "Standard", "Premium", "Platinum"
    val currentPoints: Int,
    val lifetimePoints: Int,
    val cardQrCode: String
)

@Entity(tableName = "orders")
data class OrderItemEntity(
    @PrimaryKey val itemId: String,
    val itemName: String,
    val itemPrice: Double,
    val itemCategory: String, // "Popcorn", "Drinks", "Snacks", "Hot Food", "VIP Dining"
    val imageUrl: String,
    val count: Int,
    val deliveryMethod: String, // "Seat Delivery", "Pickup Scheduling"
    val status: String // "Pending", "Preparing", "Completed"
)
