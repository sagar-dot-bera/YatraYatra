package com.example.yatrayatra

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.yatrayatra.model.BookFlightTicket
import com.example.yatrayatra.model.FlightBook
import com.example.yatrayatra.repository.FlightBookingRepository

class BookingViewModel : ViewModel() {

    private val _bookings = MutableLiveData<List<FlightBook>>()
    val booking: LiveData<List<FlightBook>> = _bookings
    val flightBookingRepository = FlightBookingRepository()


    fun fetchBooking(userId: String) {
        flightBookingRepository.fetchBooking(uid = userId, onResult = {
            //on result function
            _bookings.postValue(it)

        }, onError = {
            Log.d("BookFlightViewModel","Error in fetching data")
        })

    }
}