package com.example.yatrayatra

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.yatrayatra.model.ApiService
import com.example.yatrayatra.model.ExploreCity
import com.example.yatrayatra.model.FetchDataFromFirebase
import com.example.yatrayatra.model.Photo
import com.example.yatrayatra.model.User
import com.example.yatrayatra.repository.ApiRequestRepository
import com.example.yatrayatra.repository.UserRepository
import kotlinx.coroutines.launch

class ExploreFragementViewModel : ViewModel() {
    private var _photoList = MutableLiveData<List<Photo>>()
    val photoList: LiveData<List<Photo>> = _photoList
    private val apiRequestRepository = ApiRequestRepository(ApiService())
    private val TAG = "ExploreFragment"
    private var _user = MutableLiveData<User>()
    val user: LiveData<User> = _user
    val fetchDataFromFirebase = FetchDataFromFirebase()

    var indiaCityList = MutableLiveData<List<ExploreCity>>()
    var europeCityList = MutableLiveData<List<ExploreCity>>()
    var latinCityList = MutableLiveData<List<ExploreCity>>()
    var arabiaCityList = MutableLiveData<List<ExploreCity>>()
    val userRepository = UserRepository()


    fun setIndiaPhotoList(lst: List<ExploreCity>) {
        indiaCityList.value = lst
    }

    fun setEuropePhotoList(lst: List<ExploreCity>) {
        europeCityList.value = lst
    }

    fun setLatinPhotoList(lst: List<ExploreCity>) {
        latinCityList.value = lst
    }

    fun setArabiaPhotoList(lst: List<ExploreCity>) {
        arabiaCityList.value = lst
    }

    fun setUser(){
       viewModelScope.launch {
           val user = userRepository.fetchUserInformation()
           _user.postValue(user!!)
       }
    }

    suspend fun fetchCityList(query: String):  List<ExploreCity> {
        try {
           val lst =  fetchDataFromFirebase.fetchExploreCities(query)
           Log.d("Explore", "fetchCityList: $lst")
           return lst
       } catch (ex: Exception){
           ex.printStackTrace()
           return emptyList()
       }
    }



}