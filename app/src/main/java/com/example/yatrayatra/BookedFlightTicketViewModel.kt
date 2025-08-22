package com.example.yatrayatra

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.yatrayatra.model.BookFlightTicket
import com.example.yatrayatra.model.FlightBook

class BookedFlightTicketViewModel : ViewModel() {

    private val _bookedFlightTickets = MutableLiveData<FlightBook>()
    var bookedFlightTicket: LiveData<FlightBook> = _bookedFlightTickets //used to store ticket details
    val bookFlightTicket = BookFlightTicket()


    //method to set the ticket details
    fun setBookedFlightTickets(ticket: FlightBook) {
        _bookedFlightTickets.value = ticket
    }

    //method to cancel ticket
    fun cancelTicket(flightBook: FlightBook){
        bookFlightTicket.cancelFlightBooking(flightBook)
    }

}