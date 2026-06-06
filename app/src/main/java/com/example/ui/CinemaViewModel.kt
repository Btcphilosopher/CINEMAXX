package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.CinemaApplication
import com.example.data.model.BookingEntity
import com.example.data.model.LoyaltyEntity
import com.example.data.model.MovieEntity
import com.example.data.model.OrderItemEntity
import com.example.data.repository.CinemaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

sealed class CinemaScreen {
    object Home : CinemaScreen()
    data class MovieDetail(val movieId: String) : CinemaScreen()
    data class Booking(val movieId: String) : CinemaScreen()
    object Cart : CinemaScreen()
    object Wallet : CinemaScreen()
    object Admin : CinemaScreen()
    object Future : CinemaScreen()
}

class CinemaViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: CinemaRepository = (application as CinemaApplication).repository

    // Database Flows
    val movies: StateFlow<List<MovieEntity>> = repository.movies
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookings: StateFlow<List<BookingEntity>> = repository.bookings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val loyaltyProfile: StateFlow<LoyaltyEntity?> = repository.loyaltyProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val orders: StateFlow<List<OrderItemEntity>> = repository.orders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // UI Configuration States
    private val _currentScreen = MutableStateFlow<CinemaScreen>(CinemaScreen.Home)
    val currentScreen: StateFlow<CinemaScreen> = _currentScreen.asStateFlow()

    // Screen selection variables
    private val _selectedCinema = MutableStateFlow("London Leicester Square (IMAX)")
    val selectedCinema: StateFlow<String> = _selectedCinema.asStateFlow()

    private val _selectedDate = MutableStateFlow("Today, Jun 6")
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    private val _selectedShowtime = MutableStateFlow("19:30")
    val selectedShowtime: StateFlow<String> = _selectedShowtime.asStateFlow()

    private val _selectedFormat = MutableStateFlow("IMAX")
    val selectedFormat: StateFlow<String> = _selectedFormat.asStateFlow()

    private val _selectedSeats = MutableStateFlow<List<String>>(emptyList())
    val selectedSeats: StateFlow<List<String>> = _selectedSeats.asStateFlow()

    private val _ticketType = MutableStateFlow("Adult")
    val ticketType: StateFlow<String> = _ticketType.asStateFlow()

    // Concessions Shopping Cart (Local memory, gets persistent on placing order)
    private val _cartItems = MutableStateFlow<Map<ConcessionItem, Int>>(emptyMap())
    val cartItems: StateFlow<Map<ConcessionItem, Int>> = _cartItems.asStateFlow()

    // Dynamic Seating Map State (Simulated random occupancy per movie + showtime)
    private val _occupiedSeats = MutableStateFlow<Set<String>>(emptySet())
    val occupiedSeats: StateFlow<Set<String>> = _occupiedSeats.asStateFlow()

    // Futuristic states
    private val _voiceAssistantStatus = MutableStateFlow("Tap the mic to book tickets by voice in 2030...")
    val voiceAssistantStatus: StateFlow<String> = _voiceAssistantStatus.asStateFlow()

    private val _voiceListening = MutableStateFlow(false)
    val voiceListening: StateFlow<Boolean> = _voiceListening.asStateFlow()

    private val _selectedCinemaOccupancy = MutableStateFlow(78) // % occupancy
    val selectedCinemaOccupancy: StateFlow<Int> = _selectedCinemaOccupancy.asStateFlow()

    init {
        generateOccupiedSeats()
    }

    fun navigateTo(screen: CinemaScreen) {
        _currentScreen.value = screen
        if (screen is CinemaScreen.Booking) {
            _selectedSeats.value = emptyList()
            generateOccupiedSeats()
        }
    }

    fun selectCinema(cinema: String) {
        _selectedCinema.value = cinema
        generateOccupiedSeats()
        _selectedCinemaOccupancy.value = (60..90).random()
    }

    fun selectDate(date: String) {
        _selectedDate.value = date
        generateOccupiedSeats()
    }

    fun selectShowtime(time: String) {
        _selectedShowtime.value = time
        generateOccupiedSeats()
    }

    fun selectFormat(format: String) {
        _selectedFormat.value = format
    }

    fun selectTicketType(type: String) {
        _ticketType.value = type
    }

    fun toggleSeatSelection(seatCode: String) {
        val current = _selectedSeats.value.toMutableList()
        if (current.contains(seatCode)) {
            current.remove(seatCode)
        } else {
            current.add(seatCode)
        }
        _selectedSeats.value = current
    }

    private fun generateOccupiedSeats() {
        // Deterministic occupied seats based on hour/minute & movie selection
        val randomSeed = (_selectedShowtime.value.hashCode() + _selectedCinema.value.hashCode()) % 100
        val occupied = mutableSetOf<String>()
        val rows = listOf("A", "B", "C", "D", "E", "F", "G", "H", "J")
        for (row in rows) {
            for (col in 1..12) {
                val seat = "$row$col"
                // Seed standard occupancy rate around 60%
                val seatHash = (seat.hashCode() + randomSeed) % 10
                if (seatHash in listOf(1, 3, 5, 7, 8)) {
                    occupied.add(seat)
                }
            }
        }
        // Force key ADA seats to be standard/special
        _occupiedSeats.value = occupied
    }

    // Shopping Cart Operations
    fun addToCart(item: ConcessionItem) {
        val current = _cartItems.value.toMutableMap()
        current[item] = (current[item] ?: 0) + 1
        _cartItems.value = current
    }

    fun removeFromCart(item: ConcessionItem) {
        val current = _cartItems.value.toMutableMap()
        val count = current[item] ?: 0
        if (count > 1) {
            current[item] = count - 1
        } else {
            current.remove(item)
        }
        _cartItems.value = current
    }

    fun clearCart() {
        _cartItems.value = emptyMap()
    }

    // Process a full Ticket Purchase
    fun purchaseTickets(movie: MovieEntity, onComplete: () -> Unit) {
        viewModelScope.launch {
            val seatsList = _selectedSeats.value
            if (seatsList.isEmpty()) return@launch

            val totalPrice = seatsList.fold(0.0) { sum, seat ->
                sum + getSeatPrice(seat)
            }

            repository.createBooking(
                movieId = movie.id,
                movieTitle = movie.title,
                moviePoster = movie.posterUrl,
                cinemaName = _selectedCinema.value,
                showtime = "${_selectedDate.value} @ ${_selectedShowtime.value}",
                format = _selectedFormat.value,
                seats = seatsList,
                ticketType = _ticketType.value,
                totalPrice = totalPrice
            )

            // Clear selections
            _selectedSeats.value = emptyList()
            onComplete()
            navigateTo(CinemaScreen.Wallet)
        }
    }

    // Checkout concessions cart
    fun checkoutConcessions(deliveryMethod: String, onComplete: () -> Unit) {
        viewModelScope.launch {
            val cart = _cartItems.value
            if (cart.isEmpty()) return@launch

            for ((item, qty) in cart) {
                repository.addOrder(
                    itemName = item.name,
                    itemPrice = item.price,
                    itemCategory = item.category,
                    imageUrl = item.imageRes,
                    count = qty,
                    deliveryMethod = deliveryMethod
                )
            }
            clearCart()
            onComplete()
        }
    }

    fun deleteBooking(bookingId: String) {
        viewModelScope.launch {
            repository.refundBooking(bookingId)
        }
    }

    fun updateOrderStatus(orderId: String, status: String) {
        viewModelScope.launch {
            repository.updateOrderStatus(orderId, status)
        }
    }

    fun clearAllConcessions() {
        viewModelScope.launch {
            repository.clearConcessions()
        }
    }

    fun upgradeMembershipState(tier: String) {
        viewModelScope.launch {
            repository.updateMembershipTier(tier)
        }
    }

    fun simulateVoiceCommand(text: String) {
        _voiceListening.value = true
        _voiceAssistantStatus.value = "Recognizing: \"$text\"..."
        viewModelScope.launch {
            kotlinx.coroutines.delay(1200)
            _voiceListening.value = false
            when {
                text.contains("book", ignoreCase = true) && text.contains("dune", ignoreCase = true) -> {
                    _voiceAssistantStatus.value = "Success! Selected DUNE: PART THREE in IMAX format. Navigating to seat selection."
                    navigateTo(CinemaScreen.Booking("dune3"))
                }
                text.contains("concession", ignoreCase = true) || text.contains("popcorn", ignoreCase = true) -> {
                    _voiceAssistantStatus.value = "Added 'Caramel Cinema Gold Popcorn' to your cart. Navigating to Concessions."
                    addToCart(ConcessionItem("1", "Caramel Gold Popcorn", 8.99, "Popcorn", "https://images.unsplash.com/photo-1578242187013-4f1043f11e72?w=300&q=80"))
                    navigateTo(CinemaScreen.Cart)
                }
                text.contains("wallet", ignoreCase = true) || text.contains("ticket", ignoreCase = true) -> {
                    _voiceAssistantStatus.value = "Opening your Digital CinemaXX Wallet..."
                    navigateTo(CinemaScreen.Wallet)
                }
                else -> {
                    _voiceAssistantStatus.value = "I'm not sure how to handle \"$text\". Try saying \"Book Dune tickets\" or \"Open wallet\"!"
                }
            }
        }
    }

    // Helper: Dynamic Seat Price mapping
    fun getSeatPrice(seat: String): Double {
        val row = seat.firstOrNull() ?: 'C'
        return when (row) {
            'A', 'B' -> 12.50  // Wheelchair / Accessibility friendly frontline
            'D', 'E' -> 14.50  // Value standard seats
            'F', 'G' -> 19.50  // Premium sound-aligned center
            'H', 'J' -> 24.50  // Ultra VIP Luxury Recliner seats
            else -> 14.50
        }
    }

    fun getSeatCategory(seat: String): String {
        val row = seat.firstOrNull() ?: 'C'
        return when (row) {
            'A', 'B' -> "Wheelchair/Front Row"
            'D', 'E' -> "Standard Value"
            'F', 'G' -> "Premium Optimal"
            'H', 'J' -> "VIP Luxury Recliners"
            else -> "Standard Tier"
        }
    }

    fun scanWalletTicketSimulation(bookingId: String) {
        viewModelScope.launch {
            repository.refundBooking(bookingId) // Delete after success scanning
        }
    }

    class Factory(private val application: Application) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(CinemaViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return CinemaViewModel(application) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}

// Data holder for rich list of menu Concession Items
data class ConcessionItem(
    val id: String,
    val name: String,
    val price: Double,
    val category: String,
    val imageRes: String
)
