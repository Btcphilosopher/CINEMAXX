package com.example.data.repository

import com.example.data.local.BookingDao
import com.example.data.local.LoyaltyDao
import com.example.data.local.MovieDao
import com.example.data.local.OrderDao
import com.example.data.model.BookingEntity
import com.example.data.model.LoyaltyEntity
import com.example.data.model.MovieEntity
import com.example.data.model.OrderItemEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.util.UUID

class CinemaRepository(
    private val movieDao: MovieDao,
    private val bookingDao: BookingDao,
    private val loyaltyDao: LoyaltyDao,
    private val orderDao: OrderDao
) {
    val movies: Flow<List<MovieEntity>> = movieDao.getMovies()
    val bookings: Flow<List<BookingEntity>> = bookingDao.getBookings()
    val loyaltyProfile: Flow<LoyaltyEntity?> = loyaltyDao.getLoyaltyProfile()
    val orders: Flow<List<OrderItemEntity>> = orderDao.getOrders()

    suspend fun getMovieById(id: String): MovieEntity? {
        return movieDao.getMovieById(id)
    }

    suspend fun createBooking(
        movieId: String,
        movieTitle: String,
        moviePoster: String,
        cinemaName: String,
        showtime: String,
        format: String,
        seats: List<String>,
        ticketType: String,
        totalPrice: Double
    ): BookingEntity {
        val bookingId = "CMX-" + UUID.randomUUID().toString().take(8).uppercase()
        val booking = BookingEntity(
            bookingId = bookingId,
            movieId = movieId,
            movieTitle = movieTitle,
            moviePoster = moviePoster,
            cinemaName = cinemaName,
            showtime = showtime,
            format = format,
            seats = seats,
            ticketType = ticketType,
            totalPrice = totalPrice,
            qrCodeData = "CINEMAXX_TICKET:$bookingId",
            bookingTime = System.currentTimeMillis()
        )
        bookingDao.insertBooking(booking)

        // Award dynamic loyalty points based on total price (10 points per dollar)
        val gainedPoints = (totalPrice * 10).toInt()
        val currentProfile = loyaltyProfile.first()
        if (currentProfile != null) {
            val updatedPoints = currentProfile.currentPoints + gainedPoints
            loyaltyDao.insertLoyaltyProfile(
                currentProfile.copy(
                    currentPoints = updatedPoints,
                    lifetimePoints = currentProfile.lifetimePoints + gainedPoints
                )
            )
        }
        return booking
    }

    suspend fun addOrder(itemName: String, itemPrice: Double, itemCategory: String, imageUrl: String, count: Int, deliveryMethod: String) {
        val itemId = UUID.randomUUID().toString()
        val order = OrderItemEntity(
            itemId = itemId,
            itemName = itemName,
            itemPrice = itemPrice,
            itemCategory = itemCategory,
            imageUrl = imageUrl,
            count = count,
            deliveryMethod = deliveryMethod,
            status = "Pending"
        )
        orderDao.insertOrder(order)

        // Award points for food purchases
        val gainedPoints = (itemPrice * count * 5).toInt()
        val currentProfile = loyaltyProfile.first()
        if (currentProfile != null) {
            loyaltyDao.insertLoyaltyProfile(
                currentProfile.copy(
                    currentPoints = currentProfile.currentPoints + gainedPoints,
                    lifetimePoints = currentProfile.lifetimePoints + gainedPoints
                )
            )
        }
    }

    suspend fun updateOrderStatus(orderId: String, status: String) {
        orderDao.updateOrderStatus(orderId, status)
    }

    suspend fun deleteOrder(orderId: String) {
        orderDao.deleteOrder(orderId)
    }

    suspend fun clearConcessions() {
        orderDao.clearOrders()
    }

    suspend fun updateMembershipTier(tier: String) {
        val currentProfile = loyaltyProfile.first() ?: return
        loyaltyDao.insertLoyaltyProfile(
            currentProfile.copy(membershipTier = tier)
        )
    }

    suspend fun refundBooking(bookingId: String) {
        bookingDao.deleteBooking(bookingId)
    }

    suspend fun seedDataIfEmpty() {
        // Only seed movies if database is currently empty
        val currentMovies = movies.first()
        if (currentMovies.isEmpty()) {
            val moviesToSeed = listOf(
                MovieEntity(
                    id = "dune3",
                    title = "DUNE: PART THREE",
                    synopsis = "Paul Atreides unites with Chani and the Fremen while seeking revenge against the conspirators who destroyed his family. Facing a choice between the love of his life and the fate of the universe, he endeavors to prevent a terrible future only he can foresee.",
                    rating = "PG-13",
                    runtime = "166 mins",
                    formats = listOf("IMAX", "Dolby Cinema", "ScreenX", "Standard Digital"),
                    posterUrl = "https://images.unsplash.com/photo-1534447677768-be436bb09401?w=500&q=80",
                    trailerUrl = "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
                    genres = listOf("Sci-Fi", "Adventure", "Drama"),
                    backdropUrl = "https://images.unsplash.com/photo-1509198397868-475647b2a1e5?w=1000&q=80",
                    cast = listOf("Timothée Chalamet", "Zendaya", "Florence Pugh", "Austin Butler"),
                    director = "Denis Villeneuve",
                    releaseDate = "Dec 18, 2026",
                    section = "featured",
                    popularity = 9.8
                ),
                MovieEntity(
                    id = "avengers_sw",
                    title = "AVENGERS: SECRET WARS",
                    synopsis = "The culmination of the Multiverse Saga. Earth's Mightiest Heroes collide with unprecedented cosmic threats from across multiple parallel realities, leading to a cataclysmic restructuring of the Marvel Cinematic Universe.",
                    rating = "PG-13",
                    runtime = "182 mins",
                    formats = listOf("IMAX", "3D", "4DX", "Dolby Cinema"),
                    posterUrl = "https://images.unsplash.com/photo-1568832359672-e36cf5add75f?w=500&q=80",
                    trailerUrl = "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
                    genres = listOf("Action", "Sci-Fi", "Fantasy"),
                    backdropUrl = "https://images.unsplash.com/photo-1478760329108-5c3ed9d495a0?w=1000&q=80",
                    cast = listOf("Robert Downey Jr.", "Hugh Jackman", "Benedict Cumberbatch", "Chris Hemsworth"),
                    director = "Anthony Russo, Joe Russo",
                    releaseDate = "May 4, 2029",
                    section = "coming_soon",
                    popularity = 9.9
                ),
                MovieEntity(
                    id = "avatar3",
                    title = "AVATAR: FIRE AND ASH",
                    synopsis = "Jake Sully and Neytiri travel across the oceans and lands of Pandora to encounter the 'Ash People' — a hostile, volatile tribe of Na'vi who thrive near volcanic regions, threatening the delicate peace of the world.",
                    rating = "PG-13",
                    runtime = "154 mins",
                    formats = listOf("3D", "IMAX", "Dolby Cinema", "Standard Digital"),
                    posterUrl = "https://images.unsplash.com/photo-1451187580459-43490279c0fa?w=500&q=80",
                    trailerUrl = "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
                    genres = listOf("Sci-Fi", "Action", "Adventure"),
                    backdropUrl = "https://images.unsplash.com/photo-1446776811953-b23d57bd21aa?w=1000&q=80",
                    cast = listOf("Sam Worthington", "Zoe Saldaña", "Sigourney Weaver", "Kate Winslet"),
                    director = "James Cameron",
                    releaseDate = "Dec 19, 2026",
                    section = "trending",
                    popularity = 9.2
                ),
                MovieEntity(
                    id = "batman2",
                    title = "THE BATMAN: PART II",
                    synopsis = "Gotham City remains flooded and in complete social upheaval. Bruce Wayne delves deeper into the criminal underbelly of Gotham, hunting a new breed of psychotic masterminds emerging from the shadows.",
                    rating = "R",
                    runtime = "148 mins",
                    formats = listOf("Dolby Cinema", "ScreenX", "Standard Digital"),
                    posterUrl = "https://images.unsplash.com/photo-1509248961158-e54f6934749c?w=500&q=80",
                    trailerUrl = "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
                    genres = listOf("Crime", "Drama", "Mystery"),
                    backdropUrl = "https://images.unsplash.com/photo-1536440136628-849c177e76a1?w=1000&q=80",
                    cast = listOf("Robert Pattinson", "Zoë Kravitz", "Colin Farrell", "Jeffrey Wright"),
                    director = "Matt Reeves",
                    releaseDate = "Oct 2, 2026",
                    section = "trending",
                    popularity = 9.4
                ),
                MovieEntity(
                    id = "retro_interstellar",
                    title = "INTERSTELLAR: 15TH ANNIVERSARY SPECIAL",
                    synopsis = "Remastered in 15K IMAX for its 15th anniversary. A team of explorers travel through a newly discovered wormhole in space in a bid to secure humanity's survival on a dying Earth.",
                    rating = "PG-13",
                    runtime = "169 mins",
                    formats = listOf("IMAX", "Dolby Cinema"),
                    posterUrl = "https://images.unsplash.com/photo-1462331940025-496dfbfc7564?w=500&q=80",
                    trailerUrl = "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
                    genres = listOf("Sci-Fi", "Adventure", "Drama"),
                    backdropUrl = "https://images.unsplash.com/photo-1506318137071-a8e063b4bec0?w=1000&q=80",
                    cast = listOf("Matthew McConaughey", "Anne Hathaway", "Jessica Chastain", "Michael Caine"),
                    director = "Christopher Nolan",
                    releaseDate = "Nov 7, 2014",
                    section = "recommended",
                    popularity = 9.7
                ),
                MovieEntity(
                    id = "formula1_live",
                    title = "F1 2026 MONACO GRAND PRIX (LIVE SIMULCAST)",
                    synopsis = "Experience the legendary Monaco Grand Prix live in absolute luxury ScreenX and Dolby Atmos. Pinpoint surround sound and wide-field dual side projection place you in the heart of the Monte Carlo harbor chicane.",
                    rating = "G",
                    runtime = "120 mins",
                    formats = listOf("ScreenX", "Dolby Cinema", "Standard Digital"),
                    posterUrl = "https://images.unsplash.com/photo-1568605117036-5fe5e7bab0b7?w=500&q=80",
                    trailerUrl = "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
                    genres = listOf("Sports", "Live Stream", "Event"),
                    backdropUrl = "https://images.unsplash.com/photo-1547949003-9792a18a2601?w=1000&q=80",
                    cast = listOf("Max Verstappen", "Lewis Hamilton", "Charles Leclerc", "Lando Norris"),
                    director = "Formula 1 Host Broadcast",
                    releaseDate = "Jun 7, 2026",
                    section = "featured",
                    popularity = 9.1
                )
            )
            movieDao.insertMovies(moviesToSeed)
        }

        val currentProfile = loyaltyProfile.first()
        if (currentProfile == null) {
            val loyaltySeed = LoyaltyEntity(
                userId = "CMX-USER-2030",
                memberName = "Tom Harrison",
                membershipTier = "Premium", // "Standard", "Premium", "Platinum"
                currentPoints = 1250,
                lifetimePoints = 3750,
                cardQrCode = "CINEMAXX_MEMBER:CMX-USER-2030"
            )
            loyaltyDao.insertLoyaltyProfile(loyaltySeed)
        }
    }
}
