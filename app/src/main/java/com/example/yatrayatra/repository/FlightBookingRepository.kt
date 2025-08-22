package com.example.yatrayatra.repository

import com.example.yatrayatra.model.BookFlightTicket
import com.example.yatrayatra.model.FlightBook

class FlightBookingRepository {
    private val bookFlightTicket = BookFlightTicket()

    fun bookFlightTicket(flightBook: FlightBook) {
        bookFlightTicket.bookFlightTicket(flightBook)
    }

    fun cancelTicket(flightBook: FlightBook){
        bookFlightTicket.cancelFlightBooking(flightBook)
    }

    fun fetchBooking(uid: String,onResult: (List<FlightBook>) -> Unit, onError: (Exception) -> Unit){
        bookFlightTicket.fetchBooking(uid,onResult,onError)
    }
}