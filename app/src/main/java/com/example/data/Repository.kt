package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class SenthurRepository(private val database: AppDatabase) {

    private val driverDao = database.driverDao()
    private val bookingDao = database.bookingDao()
    private val reviewDao = database.reviewDao()

    val allDrivers: Flow<List<Driver>> = driverDao.getAllDrivers()
    val allBookings: Flow<List<Booking>> = bookingDao.getAllBookings()
    val allReviews: Flow<List<Review>> = reviewDao.getAllReviews()

    suspend fun insertBooking(booking: Booking): Long {
        return bookingDao.insertBooking(booking)
    }

    suspend fun updateBookingStatus(id: Int, status: String) {
        bookingDao.updateBookingStatus(id, status)
    }

    suspend fun deleteBooking(id: Int) {
        bookingDao.deleteBooking(id)
    }

    suspend fun insertDriver(driver: Driver) {
        driverDao.insertDriver(driver)
    }

    suspend fun insertReview(review: Review) {
        reviewDao.insertReview(review)
    }

    /**
     * Prepopulates drivers and some sample feedback if the database is empty.
     */
    suspend fun prepopulateIfEmpty() {
        // Prepopulate drivers if empty
        val currentDrivers = allDrivers.first()
        if (currentDrivers.isEmpty()) {
            val initialDrivers = listOf(
                Driver(
                    name = "Ramesh Babu",
                    phone = "9952829670",
                    experienceYears = 5,
                    rating = 4.8f,
                    hillsSkill = true,
                    verified = true,
                    status = "Available"
                ),
                Driver(
                    name = "Murugan",
                    phone = "9952829670",
                    experienceYears = 7,
                    rating = 4.7f,
                    hillsSkill = true,
                    verified = true,
                    status = "Available"
                ),
                Driver(
                    name = "Selvakumar",
                    phone = "9952829670",
                    experienceYears = 6,
                    rating = 4.9f,
                    hillsSkill = true,
                    verified = true,
                    status = "Available"
                ),
                Driver(
                    name = "Suresh",
                    phone = "9952829670",
                    experienceYears = 8,
                    rating = 4.6f,
                    hillsSkill = true,
                    verified = true,
                    status = "Available"
                )
            )
            driverDao.insertDrivers(initialDrivers)
        }

        // Prepopulate feedback items if empty
        val currentReviews = allReviews.first()
        if (currentReviews.isEmpty()) {
            val initialReviews = listOf(
                Review(
                    author = "Karthik",
                    rating = 5.0f,
                    comment = "Excellent service! Driver was on time, knew the shortcuts, and drove extremely safely."
                ),
                Review(
                    author = "Suresh Kumar",
                    rating = 5.0f,
                    comment = "Very safe driving and polite behavior. We booked them for hills driving to Kodai and it was seamless."
                ),
                Review(
                    author = "Manoj",
                    rating = 4.0f,
                    comment = "Nice experience. Booking was quick, professional drivers, will book again!"
                )
            )
            for (rev in initialReviews) {
                reviewDao.insertReview(rev)
            }
        }
    }
}
