package com.example.yatrayatra

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.yatrayatra.model.ApiService
import com.example.yatrayatra.model.FetchDataFromFirebase
import com.example.yatrayatra.model.Hotel
import com.example.yatrayatra.model.HotelCity
import com.example.yatrayatra.model.Photo
import com.example.yatrayatra.repository.ApiRequestRepository
import kotlinx.coroutines.launch
import org.json.JSONObject

class SearchViewModel : ViewModel() {
    private val TAG = "SearchViewModel"
    private var _cityList = MutableLiveData<List<HotelCity>>()
    val cityList: LiveData<List<HotelCity>> = _cityList
    val apiRequestRepository = ApiRequestRepository(ApiService())
    private var _accessToken = MutableLiveData<String>()
    val accessToken: LiveData<String> = _accessToken
    private val _hotelList = MutableLiveData<List<Hotel>>()
    val hotelList: LiveData<List<Hotel>> = _hotelList
    private var _photoList = MutableLiveData<List<Photo>>()
    val photoList = _photoList
    var _searchText = MutableLiveData<String>()
    val searchText: LiveData<String> = _searchText
    //in situation where we can not fetch data from api we fetch data from data base
    private val fetchDataFromFirebase = FetchDataFromFirebase() // reference to fetchDataFromFirebase to fetch data from database

    fun makeAuthenticatedCall(accessToken: String, requestUrl: String,search: String) {
        Log.d(TAG, "makeAuthenticatedCall: $accessToken")
        apiRequestRepository.makeAuthRequest(
            requestUrl = requestUrl,
            token = accessToken,
            onResult =  { response ->
                try {
                    //temporary mutable list to store user city list
                    val cityList = mutableListOf<HotelCity>()
                    //extract data from response
                    val cityResponse =
                        response?.let { JSONObject(it) } // Convert the response to a JSONObject
                    val dataArray =
                        cityResponse?.getJSONArray("data") // get the data array from cityResponse
                    if (dataArray != null) {
                        //iterating through data array
                        for (i in 0 until dataArray.length()) {
                            val cityJson = dataArray.getJSONObject(i)
                            val addressJson = cityJson.getJSONObject("address")
                            //creating city object
                            val city = HotelCity(
                                cityName = cityJson.getString("name"),
                                cityCode = cityJson.getString("iataCode"),
                                countryCode = addressJson.getString("countryCode")
                            )
                            cityList.add(city)
                            Log.d(TAG, "makeAuthenticatedCall: ${city.toString()} added")

                        }
                        _cityList.postValue(cityList)
                        Log.d(TAG, "_cityList value set")
                    }
                } catch (ex: Exception) {
                    ex.printStackTrace()
                }
            },
            onFailure = {
                 viewModelScope.launch {
                     val lst = fetchDataFromFirebase.fetchHotelCity(search)
                     _cityList.postValue(lst)
                     Log.d(TAG,"_cityList value set")

                     if(lst.isEmpty()){
                      Log.d("City List is empty","true")
                     }

                 }
            }
        )
    }

    fun getAccessToken(tokenUrl: String, clientId: String, clientSecret: String) {
        apiRequestRepository.getOAuthToken(
            tokenUrl = tokenUrl,
            clientId = clientId,
            clientSecret = clientSecret
        ) {
            _accessToken.postValue(it)
        }
    }

    fun makeApiRequestForHotelList(requestUrl: String, accessToken: String,city: String) {
        apiRequestRepository.makeAuthRequest(
            requestUrl = requestUrl,
            token = accessToken,
            onResult = { response ->
                try {
                    val hotelList = mutableListOf<Hotel>()
                    val hotelResponse = response?.let { JSONObject(it) }
                    val dataArray = hotelResponse?.getJSONArray("data")

                    if (dataArray != null) {
                        for (i in 0 until dataArray.length()) {
                            val hotelJson = dataArray.getJSONObject(i)

                            val hotelName = if (hotelJson.has("name")) {
                                hotelJson.getString("name")
                            } else {
                                "NaN"
                            }
                            val hotelId = if (hotelJson.has("hotelId")) {
                                hotelJson.getString("hotelId")
                            } else {
                                "NaN"
                            }
                            val rating = if (hotelJson.has("rating")) {
                                hotelJson.getString("rating")
                            } else {
                                "NaN"
                            }
                            val distance = hotelJson.getJSONObject("distance")
                            val distanceFromCityCenter = distance.getString("value") ?: "NaN"

                            val hotel = Hotel(
                                hotelId = hotelId,
                                name = hotelName,
                                rating = rating,
                                fromCityCenter = distanceFromCityCenter
                            )

                            hotelList.add(hotel)
                            Log.d(TAG,"hotel added $hotel")
                        }
                        _hotelList.postValue(hotelList)
                        Log.d(TAG,"hotel list set")
                    }

                } catch (ex: Exception) {
                    ex.printStackTrace()
                }
            },
            onFailure = {
                viewModelScope.launch {
                    fetchDataFromFirebase.fetchHotelData(city).let {
                        _hotelList.postValue(it)
                    }
                }
            }
        )
    }

    fun makePixelsRequest(requestUrl: String, apiKey: String) {
        Log.d(TAG, "makePixelsRequest: $requestUrl")
        apiRequestRepository.makeRequestToPixels(
            requestUrl = requestUrl,
            apiKey = apiKey
        ) { response ->
            try {
                Log.d(TAG,"${response.toString()}")
                val photoList = mutableListOf<Photo>()
                val photoResponse = response?.let { JSONObject(it) }
                Log.d(TAG, "makePixelsRequest: $photoResponse")
                val photosArray = photoResponse!!.getJSONArray("photos")
                Log.d(TAG,"photosArray: ${photosArray.length()}")
                for(i in 0 until photosArray.length()){
                    Log.d(TAG,"makePixelsRequest: $i")
                    val photoJson = photosArray.getJSONObject(i)

                    val url = if(photoJson.has("url")) { photoJson.getString("url")} else { "NaN"}
                    Log.d(TAG,"url: $url")
                    val photoSrc = photoJson.getJSONObject("src")
                    Log.d(TAG,"url: $photoSrc")
                    val landscape = photoSrc.getString("landscape")
                    Log.d(TAG,"url: $landscape")
                    val portrait = photoSrc.getString("portrait")
                    Log.d(TAG,"url: $portrait")


                    photoList.add(Photo(url,landscape,portrait))
                    Log.d(TAG,"photo added")

                }
                _photoList.postValue(photoList)
                Log.d(TAG,"_photoList value set")

            } catch (ex: Exception) {
                ex.printStackTrace()
            }

        }
    }


}