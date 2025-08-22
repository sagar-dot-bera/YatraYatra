package com.example.yatrayatra

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.yatrayatra.model.ApiService
import com.example.yatrayatra.model.FetchDataFromFirebase
import com.example.yatrayatra.model.Photo
import com.example.yatrayatra.model.PlaceDescription
import com.example.yatrayatra.repository.ApiRequestRepository
import org.json.JSONObject

class PlaceDescriptionViewModel : ViewModel() {

    private var _photoList = MutableLiveData<List<Photo>>()
    val photo: LiveData<List<Photo>> = _photoList
    val fetchDataFromFirebase = FetchDataFromFirebase()
    private val _placeDetail = MutableLiveData<PlaceDescription>()
    val placeDescription: LiveData<PlaceDescription> = _placeDetail
    private val TAG = "PlacesDescriptionViewModel"




    suspend fun getPlaceDescription(query: String){
        try {
            val placeDescription = fetchDataFromFirebase.fetchPlaceDescription(query)

            assert(placeDescription != null)
            _placeDetail.postValue(placeDescription!!)
        } catch (ex: Exception){
            ex.printStackTrace()
            Log.d(TAG,"getPlaceDescription: ${ex.message}")
        }

    }
}