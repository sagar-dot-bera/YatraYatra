package com.example.yatrayatra

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class TravellerAndClassViewModel : ViewModel() {
    private var _adultTravellerCount = MutableLiveData<Int>()
    private var _childrenTravellerCount = MutableLiveData<Int>()
    private var _infantTravellerCount = MutableLiveData<Int>()
    private var _travellerClass = MutableLiveData<String>()
    private var _totalTravellerCount = MutableLiveData<Int>()

    val adultTravellerCount: LiveData<Int> = _adultTravellerCount
    val childrenTravellerCount: LiveData<Int> = _childrenTravellerCount
    val infantTravellerCount: LiveData<Int> = _infantTravellerCount
    val travellerClass: LiveData<String> = _travellerClass
    val totalTravellerCount: LiveData<Int> = _totalTravellerCount

    init {
        _adultTravellerCount.value = 1
        _childrenTravellerCount.value = 0
        _infantTravellerCount.value = 0
        _travellerClass.value = "Economy"
        _totalTravellerCount.value = 1
    }


    fun setAdultTravellerCount(count: Int) {
        _adultTravellerCount.value = count
    }

    fun setInfantTravellerCount(count: Int){
        _infantTravellerCount.value = count
    }

    fun setChildrenTravellerCount(count: Int){
        _childrenTravellerCount.value = count
    }

    fun setTravellerClass(travellerClass: String){
        _travellerClass.value = travellerClass
    }

    fun setTotalTravellerCount(){
        _totalTravellerCount.value = _adultTravellerCount.value!! + _childrenTravellerCount.value!! + _infantTravellerCount.value!!
    }

    fun ifSameValue(count: Int){
        _totalTravellerCount.value  = _totalTravellerCount.value?.minus(count)
    }

}