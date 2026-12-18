package se.yrgo.theater.service

import org.springframework.stereotype.Service
import se.yrgo.theater.domain.Seat

@Service
class BookingService {
    private val hiddenSeats = mutableSetOf<Seat>()
    private val bookedSeats = mutableSetOf<Seat>()

    fun isSeatAvailable(seat: Seat): Boolean =
        seat !in bookedSeats
}