package com.example.yatrayatra

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.yatrayatra.model.FlightSearch
import com.example.yatrayatra.model.Segment

class FlightReviewViewModel : ViewModel() {
    // TODO: Implement the ViewModel

    private val _segmentList = MutableLiveData<List<Segment>>()
    val segmentList = _segmentList //reference used to hold data about flight
    private val _flightDetails = MutableLiveData<FlightSearch>()
    var flightDetails = _flightDetails
    private val _position = MutableLiveData<Int>()
    val position = _position


    //various setter methods for viewmodel
    fun setSegmentList(list: List<Segment>){
        _segmentList.value = list
    }

    fun setPosition(position: Int){
        _position.value = position
    }

    fun setFlightDetails(flightDetail: FlightSearch){
        _flightDetails.value = flightDetail
    }
}