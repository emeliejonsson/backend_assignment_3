package se.yrgo.theater.controller

import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PostMapping
import se.yrgo.theater.dto.CheckAvailabilityBackingBean
import se.yrgo.theater.service.BookingService
import se.yrgo.theater.service.TheaterService

@Controller
class MainController(private val theaterService: TheaterService, private val bookingService: BookingService) {

    @GetMapping("/")
    fun checkAvailability(model : Model): String {
        val bean = CheckAvailabilityBackingBean()

        bean.selectedSeatNum = 10
        bean.selectedSeatRow = 'F'
        bean.result = "Seat is available for booking"

        model.addAttribute("bean", bean)

        return "seatBooking"
    }

    @PostMapping("/checkAvailability")
    fun checkAvailability(@ModelAttribute("bean") bean : CheckAvailabilityBackingBean): String {
        val seat = theaterService.find(bean.selectedSeatNum, bean.selectedSeatRow)
        bean.result = when {
            seat == null -> "Seat ${bean.selectedSeatNum}${bean.selectedSeatRow} not found."
            bookingService.isSeatAvailable(seat) -> "Seat ${bean.selectedSeatNum}${bean.selectedSeatRow} is available for booking."
            else -> "Seat ${bean.selectedSeatNum}${bean.selectedSeatRow} is not available for booking."
        }
        return "seatBooking"
    }

}