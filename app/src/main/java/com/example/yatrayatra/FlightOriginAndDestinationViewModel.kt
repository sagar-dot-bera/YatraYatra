package com.example.yatrayatra

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.yatrayatra.model.ApiService
import com.example.yatrayatra.model.City
import com.example.yatrayatra.model.FetchDataFromFirebase
import com.example.yatrayatra.repository.ApiRequestRepository
import kotlinx.coroutines.launch
import org.json.JSONObject

class FlightOriginAndDestinationViewModel : ViewModel() {
    private val TAG = "FlightOriginAndDestinationViewModel"
    var _token = MutableLiveData<String>()
    val token: LiveData<String> = _token
    private var _requestResponse = MutableLiveData<String>()
    val requestResponse: LiveData<String> = _requestResponse
    private val apiService = ApiService()
    var _originSearchText = MutableLiveData<String>()
    val originSearchText: LiveData<String> = _originSearchText
    var _destinationSearchText = MutableLiveData<String>()
    val destinationSearchText: LiveData<String> = _destinationSearchText
    private var _cityList = MutableLiveData<MutableList<City>>()
    val cityList: LiveData<MutableList<City>> get() = _cityList
    private val apiRequestRepository = ApiRequestRepository(apiService)
    private var _isAirportNameCorrect = MutableLiveData<Boolean>()
    val isAirportNameCorrect: LiveData<Boolean> = _isAirportNameCorrect
    //in situation where we can not fetch data from api we fetch data from data base
    private val fetchDataFromFirebase = FetchDataFromFirebase() // reference to fetchDataFromFirebase to fetch data from database

    init {
        _isAirportNameCorrect.value = false
        _destinationSearchText.value = ""
        _originSearchText.value = ""
    }

    fun getToken(clientId: String, clientSecret: String, tokenUrl: String) {
        Log.d(TAG, "getToken invoked")
        apiRequestRepository.getOAuthToken(
            clientSecret = clientSecret,
            clientId = clientId,
            tokenUrl = tokenUrl
        ) { accessToken ->
            _token.postValue(accessToken!!)
            Log.d(TAG, "getToken mutable token live data: ${_token.value}")
        }
    }

    //method to make api call to location api
    fun makeAuthenticatedCall(accessToken: String, requestUrl: String,search: String) {
        Log.d(TAG, "makeAuthenticatedCall: $accessToken")
        apiRequestRepository.makeAuthRequest(
            requestUrl = requestUrl,
            token = accessToken,
            onResult = { response ->
                try {
                    //temporary mutable list to store user city list
                    val cityList = mutableListOf<City>()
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
                            val city = City(
                                cityName = cityJson.getString("name"),
                                airportCode = cityJson.getString("iataCode"),
                                cityCode = addressJson.getString("cityCode"),
                                countryName = addressJson.getString("countryName"),
                                countryCode = addressJson.getString("countryCode"),
                                airportName = cityJson.getString("name")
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
                   val lst = fetchDataFromFirebase.fetchFlightOriginAndDestinationData(search)
                   if (lst.isNotEmpty()){
                       _cityList.postValue(lst)
                   } else {
                       Log.d(TAG,"list is empty")
                   }
               }
            }
        )


    }

    fun setOriginSearchText(text: String) {
        _originSearchText.value = text

    }

    fun setDestinationSearchText(text: String) {
        _destinationSearchText.value = text
    }

    fun isAirportNameValid() {
        val isAirportNameCorrectPattern = Regex("^[A-Z]{3} - .+$")

        _isAirportNameCorrect.value =
            isAirportNameCorrectPattern.matches(_destinationSearchText.value!!) && isAirportNameCorrectPattern.matches(
                _originSearchText.value!!
            )
    }

}