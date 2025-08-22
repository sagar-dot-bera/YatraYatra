package com.example.yatrayatra

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.yatrayatra.model.ApiService
import com.example.yatrayatra.model.BillingDetail
import com.example.yatrayatra.model.FlightBook
import com.example.yatrayatra.model.FlightSearch
import com.example.yatrayatra.repository.FlightBookingRepository
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class BookFlightViewModel : ViewModel() {
    // TODO: Implement the ViewModel

    val TAG = "BookFlightViewmodel"
    private var _flightBookingDate =
        MutableLiveData<String>() // property to store flight booking date
    val flightBookingData: LiveData<String> =
        _flightBookingDate // immutable property to store flight booking date

    var _fromCity = MutableLiveData<String>()
    val fromCity: LiveData<String> = _fromCity
    var _toCity = MutableLiveData<String>()
    val toCity: LiveData<String> = _toCity
    var _fromCityCode = MutableLiveData<String>()
    val fromCityCode: LiveData<String> = _fromCityCode
    var _toCityCode = MutableLiveData<String>()
    val toCityCode: LiveData<String> = _toCityCode


    init {
        _flightBookingDate.value = formatDate(LocalDate.now())
        _fromCity.value = "Enter origin"
        _toCity.value = "Enter Destination"
        _toCityCode.value = "To"
        _fromCityCode.value = "From"
    }

    fun setFlightBookingDate(date: LocalDate) {
        _flightBookingDate.value = formatDate(date)
    }

    //function to format date into eee, dd mmm (i.e mon, 06 aug) format
    private fun formatDate(date: LocalDate): String {
        val dateFormatter = DateTimeFormatter.ofPattern("EEE, dd MMMM")
        val formattedDate = dateFormatter.format(date)

        return formattedDate
    }

    //following are the functions to set the flight origin and destination

    fun setFromCity(city: String){
        _fromCity.value = city
    }

    fun setToCity(city: String){
        _toCity.value = city
    }

    fun setFromCityCode(cityCode: String){
        _fromCityCode.value = cityCode
    }

    fun setToCityCode(cityCode: String){
        _toCityCode.value = cityCode
    }

    fun formatFirstToCapital(str: String): String {
        return str.trim().lowercase().replaceFirstChar { it.uppercase() }
    }




}