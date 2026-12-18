package se.yrgo.theater.controller

import se.yrgo.theater.data.SeatRepository
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import se.yrgo.theater.domain.Seat
import se.yrgo.theater.dto.CheckAvailabilityBackingBean
import se.yrgo.theater.service.BookingService
import se.yrgo.theater.service.TheaterService

@Controller
class MainController(
    private val theaterService: TheaterService,
    private val bookingService: BookingService,
    private val seatRepository: SeatRepository
) {

    @GetMapping("/")
    fun homePage(model: Model): String {
        model.addAttribute("bean", CheckAvailabilityBackingBean())
        return "seatBooking"
    }

    @PostMapping("/checkAvailability")
    fun checkAvailability(@ModelAttribute("bean") bean: CheckAvailabilityBackingBean, model: Model): String {
        val seat = theaterService.find(bean.selectedSeatNum, bean.selectedSeatRow)
        bean.result = when {
            seat == null -> "Seat ${bean.selectedSeatNum}${bean.selectedSeatRow} not found."
            bookingService.isSeatAvailable(seat) -> "$seat is available for booking."
            else -> "$seat is not available for booking."
        }
        model.addAttribute("bean", bean)
        return "seatBooking"
    }

    @GetMapping("/bootstrap")
    fun createInitialData(model: Model): String {
        seatRepository.saveAll(theaterService.seats)
        return homePage(model)
    }

    @GetMapping("/row/{row}")
    fun showRow(@PathVariable("row") row: Char, model: Model): String {
        model.addAttribute("row", row)
        model.addAttribute("seats", seatRepository.findByRow(row))
        return "seatRow"
    }
}