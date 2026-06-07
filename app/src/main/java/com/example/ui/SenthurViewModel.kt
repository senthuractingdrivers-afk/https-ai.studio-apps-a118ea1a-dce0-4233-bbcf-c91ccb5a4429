package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class SenthurViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository = SenthurRepository(db)

    // Expose database flows
    val drivers: StateFlow<List<Driver>> = repository.allDrivers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookings: StateFlow<List<Booking>> = repository.allBookings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val reviews: StateFlow<List<Review>> = repository.allReviews
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // UI state states for booking form
    var fullName = MutableStateFlow("")
    var mobileNumber = MutableStateFlow("")
    var pickupLocation = MutableStateFlow("")
    var dropLocation = MutableStateFlow("")
    var bookingDate = MutableStateFlow("")
    var bookingTime = MutableStateFlow("")
    var vehicleType = MutableStateFlow("Sedan") // Sedan, SUV, Hatchback, Premium
    var selectedDriverId = MutableStateFlow<Int?>(null)

    // Current tracking ride state
    private val _trackingRide = MutableStateFlow<Booking?>(null)
    val trackingRide: StateFlow<Booking?> = _trackingRide.asStateFlow()

    // Tracking telemetry (simulated real-time location moving)
    private val _trackingProgress = MutableStateFlow(0f) // 0.0 to 1.0
    val trackingProgress: StateFlow<Float> = _trackingProgress.asStateFlow()

    private val _trackingSpeed = MutableStateFlow(42) // km/h
    val trackingSpeed: StateFlow<Int> = _trackingSpeed.asStateFlow()

    private val _trackingEtaMinutes = MutableStateFlow(25)
    val trackingEtaMinutes: StateFlow<Int> = _trackingEtaMinutes.asStateFlow()

    private val _trackingDistanceKm = MutableStateFlow(12.4)
    val trackingDistanceKm: StateFlow<Double> = _trackingDistanceKm.asStateFlow()

    val vehicleTypes = listOf("Sedan", "SUV", "Hatchback", "Premium Auto")
    val localRegions = listOf("Theni", "Bodinayakanur", "Periyakulam", "Uthamapalayam", "Cumbum", "Andipatti", "Kambam", "All Over Tamil Nadu")

    init {
        viewModelScope.launch {
            repository.prepopulateIfEmpty()
        }
        // Start simulated telemetry update loop
        viewModelScope.launch {
            while (true) {
                delay(2000)
                if (_trackingRide.value != null && _trackingProgress.value < 1.0f) {
                    val nextProgress = _trackingProgress.value + 0.05f
                    if (nextProgress >= 1.0f) {
                        _trackingProgress.value = 1.0f
                        _trackingSpeed.value = 0
                        _trackingEtaMinutes.value = 0
                        _trackingDistanceKm.value = 0.0
                        // Automatically update booking status to Completed!
                        _trackingRide.value?.let { ride ->
                            repository.updateBookingStatus(ride.id, "Completed")
                        }
                    } else {
                        _trackingProgress.value = nextProgress
                        _trackingSpeed.value = (35..55).random()
                        val originalMinutes = 25
                        _trackingEtaMinutes.value = ((1.0f - nextProgress) * originalMinutes).toInt().coerceAtLeast(1)
                        val originalDist = 18.5
                        _trackingDistanceKm.value = String.format("%.1f", (1.0f - nextProgress) * originalDist).toDouble()
                    }
                }
            }
        }
    }

    fun selectDriverForBooking(driverId: Int) {
        selectedDriverId.value = driverId
    }

    fun setBookingForm(pickup: String, drop: String) {
        pickupLocation.value = pickup
        dropLocation.value = drop
    }

    suspend fun createBooking(
        name: String,
        phone: String,
        pickup: String,
        drop: String,
        date: String,
        time: String,
        vehicle: String,
        driverObj: Driver?
    ): Boolean {
        if (name.isBlank() || phone.isBlank() || pickup.isBlank() || drop.isBlank() || date.isBlank() || time.isBlank()) {
            return false
        }

        val price = calculateEstimatedPrice(pickup, drop, vehicle)
        val dId = driverObj?.id
        val dName = driverObj?.name ?: "Senthur Assigned Driver"
        val dPhone = driverObj?.phone ?: "9952829670"

        val newBooking = Booking(
            fullName = name,
            phone = phone,
            pickup = pickup,
            dropoff = drop,
            date = date,
            time = time,
            vehicleType = vehicle,
            status = "Confirmed", // Instant confirmation!
            driverId = dId,
            driverName = dName,
            driverPhone = dPhone,
            price = price
        )

        val insertedId = repository.insertBooking(newBooking)
        val createdBooking = newBooking.copy(id = insertedId.toInt())
        _trackingRide.value = createdBooking
        _trackingProgress.value = 0f
        _trackingEtaMinutes.value = 25
        _trackingDistanceKm.value = 18.5
        
        // Reset booking form fields
        resetForm()
        return true
    }

    private fun resetForm() {
        fullName.value = ""
        mobileNumber.value = ""
        pickupLocation.value = ""
        dropLocation.value = ""
        bookingDate.value = ""
        bookingTime.value = ""
        selectedDriverId.value = null
    }

    fun startTracking(booking: Booking) {
        _trackingRide.value = booking
        _trackingProgress.value = 0f
        _trackingEtaMinutes.value = 25
        _trackingDistanceKm.value = 18.5
    }

    fun submitReview(authorName: String, rating: Float, commentText: String) = viewModelScope.launch {
        if (authorName.isNotBlank() && commentText.isNotBlank()) {
            val rev = Review(author = authorName, rating = rating, comment = commentText)
            repository.insertReview(rev)
        }
    }

    fun deleteBooking(id: Int) = viewModelScope.launch {
        repository.deleteBooking(id)
        if (_trackingRide.value?.id == id) {
            _trackingRide.value = null
        }
    }

    private fun calculateEstimatedPrice(pickup: String, drop: String, vehicle: String): Double {
        // Base fair calculated from region distances
        val basePrice = when {
            pickup.lowercase() == "theni" && drop.lowercase() == "cumbum" -> 650.0
            pickup.lowercase() == "theni" && drop.lowercase() == "all over tamil nadu" -> 1500.0
            pickup.lowercase() == "theni" && drop.lowercase() == "bodinayakanur" -> 350.0
            else -> 450.0
        }
        val vehicleMultiplier = when(vehicle.lowercase()) {
            "suv" -> 1.3
            "premium auto" -> 0.8
            else -> 1.0
        }
        return basePrice * vehicleMultiplier
    }
}
