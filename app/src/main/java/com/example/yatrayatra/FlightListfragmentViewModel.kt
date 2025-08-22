package com.example.yatrayatra

import android.annotation.SuppressLint
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.yatrayatra.model.AirPortInfo
import com.example.yatrayatra.model.ApiService
import com.example.yatrayatra.model.CarrierInfo
import com.example.yatrayatra.model.FetchDataFromFirebase
import com.example.yatrayatra.model.FlightInformation
import com.example.yatrayatra.model.FlightSearch
import com.example.yatrayatra.model.Itineraries
import com.example.yatrayatra.model.Segment
import com.example.yatrayatra.repository.ApiRequestRepository
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.text.DecimalFormat
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale
import kotlin.math.min

class FlightListfragmentViewModel() : ViewModel() {
    private val TAG = "FlightListfragmentViewModel"
    private var _flightSearchList = MutableLiveData<List<FlightSearch>>()
    private var _authToken = MutableLiveData<String>()
    val authToken: LiveData<String> = _authToken
    val flightSearch: LiveData<List<FlightSearch>> = _flightSearchList
    //flight Origin And Destination information to be used in flight search list
    private var _flightOriginAndDestination = MutableLiveData<FlightInformation>()
    val flightOriginAndDestination: LiveData<FlightInformation> = _flightOriginAndDestination

    private val apiRequestRepository =
        ApiRequestRepository(ApiService()) //getting reference to ApiRequestRepository
    //in situation where we can not fetch data from api we fetch data from data base
    private val fetchDataFromFirebase = FetchDataFromFirebase() // reference to fetchDataFromFirebase to fetch data from database


    //in case if api fails to fetch data we need to get data from database
    fun fetchFlightSearchList(
        accessToken: String,
        requestUrl: String,
        from: String, //if api don't respond this values are passed to database fetch method
        to: String,
    ) {
        Log.d(TAG, "call back invoked")
        apiRequestRepository.makeAuthRequest(
            requestUrl = requestUrl,
            token = accessToken,
            onResult = { response ->
                if (response != null) {
                    //parse response
                    Log.d(TAG, "fetchFlightSearchList: $response")
                    _flightSearchList.postValue(parseFlightSearchResponse(response))
                }
            },
            onFailure = {
                viewModelScope.launch() {
                    fetchDataFromFirebase.fetchFlightSearchData(origin = from, destination = to)
                        .let {
                            //adding flight origin and destination details
                            for (i in it) {
                                i.flightInformation = flightOriginAndDestination.value!!
                            }

                            _flightSearchList.postValue(it)
                        }
                }
            })
    }

    private fun parseFlightSearchResponse(response: String): List<FlightSearch> {
        val flightSearchList = mutableListOf<FlightSearch>()

        val mainJsonObject = JSONObject(response)
        val dataArray = mainJsonObject.getJSONArray("data")
        val dictionaryObject = mainJsonObject.getJSONObject("dictionaries")

        Log.d(TAG, "parseFlightSearchResponse: invoked")
        //iterate through data array
        try {
            for (i in 0 until dataArray.length()) {
                val itinerariesJsonArray = dataArray.getJSONObject(i).getJSONArray("itineraries")
                Log.d(TAG, itinerariesJsonArray.toString())
                val segmentArray = itinerariesJsonArray.getJSONObject(0).getJSONArray("segments")
                Log.d(TAG, segmentArray.toString())
                val segmentList = mutableListOf<Segment>() // list hold segment objects
                for (j in 0 until segmentArray.length()) {
                    Log.d(TAG, "inner loop invoked")
                    val departureJsonObject =
                        segmentArray.getJSONObject(j).getJSONObject("departure")
                    val arrivalJsonObject = segmentArray.getJSONObject(j).getJSONObject("arrival")
                    val carrierCode = segmentArray.getJSONObject(j).getString("carrierCode")
                    val aircraftCode =
                        segmentArray.getJSONObject(j).getJSONObject("aircraft").getString("code")
                    val departure = airPortInfoParser(departureJsonObject)

                    val arrival = airPortInfoParser(arrivalJsonObject)


                    val duration =
                        parseDuration(segmentArray.getJSONObject(j).getString("duration"))
                    //getting carrier info from dictionary
                    Log.d(TAG, "carrier code $carrierCode")
                    val carrierName =
                        if (dictionaryObject.getJSONObject("carriers").has(carrierCode)) {
                            dictionaryObject.getJSONObject("carriers").getString(carrierCode)
                        } else {
                            "NaN"
                        }
                    Log.d(TAG, "carrier name $carrierName")
                    val carrierInfo =
                        CarrierInfo(
                            carrierCode = carrierCode,
                            carrierName = formatFirstToCapital(carrierName)
                        )

                    val segment = Segment(
                        departure = departure,
                        arrival = arrival,
                        carrierCode = carrierCode,
                        aircraftCode = aircraftCode,
                        carrierInfo = carrierInfo,
                        duration = duration
                    )
                    Log.d(TAG, "segment $segment")
                    segmentList.add(segment)

                }
                //getting price from json
                //getting total duration
                val totalDuration =
                    parseDuration(itinerariesJsonArray.getJSONObject(0).getString("duration"))
                val iteneraries = Itineraries(segments = segmentList, durations = totalDuration)
                //getting price from json
                val priceJsonObject = dataArray.getJSONObject(i).getJSONObject("price")
                val price = formatNumber(priceJsonObject.getString("grandTotal"))
                val currency = priceJsonObject.getString("currency")
                val base = priceJsonObject.getString("base")
                val fees = priceJsonObject.getJSONArray("fees")
                val feesList = mutableListOf<String>()
                for (k in 0 until fees.length()) {
                    feesList.add(fees.getJSONObject(k).getString("amount"))
                }
                //price object for flight data
                val priceObject = com.example.yatrayatra.model.Price(
                    currency = currency,
                    total = price,
                    base = base,
                    fees = feesList,
                    grandTotal = price
                )

                //creating flight search object

                val flightSearch = FlightSearch(
                    itineraries = iteneraries,
                    price = priceObject,
                    carrierName = CarrierInfo(
                        carrierCode = iteneraries.segments[0].carrierCode,
                        carrierName = formatFirstToCapital(iteneraries.segments[0].carrierInfo.carrierName)
                    ),
                    flightInformation = flightOriginAndDestination.value!!
                )

                //add flight search object
                flightSearchList.add(flightSearch)

            }
        } catch (e: Exception) {
            e.message
        }
        return flightSearchList
    }

    //air port information parser
    private fun airPortInfoParser(airPortInfoJsonObject: JSONObject): AirPortInfo {
        return AirPortInfo(
            iataCode = airPortInfoJsonObject.getString("iataCode"),
            terminal = if (airPortInfoJsonObject.has("terminal")) {
                airPortInfoJsonObject.getString("terminal")
            } else {
                "NaN"
            },
            atTime = parseDateTime(airPortInfoJsonObject.getString("at"))
        )
    }

    //method to get access token
    fun getAccessToken(tokenUrl: String, clientId: String, clientSecret: String) {
        apiRequestRepository.getOAuthToken(
            clientId = clientId,
            clientSecret = clientSecret,
            tokenUrl = tokenUrl
        ) {
            _authToken.postValue(it)
        }
    }

    @SuppressLint("DefaultLocale")
    private fun parseDateTime(timeStamp: String): String {
        val formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME
        val localDate = LocalDateTime.parse(timeStamp, formatter)

        // Format hours and minutes to always have two digits
        val formattedHour = String.format("%02d", localDate.hour)
        val formattedMinute = String.format("%02d", localDate.minute)

        return "$formattedHour:$formattedMinute"
    }

    private fun parseDuration(duration: String): String {
        val parsedDuration = Duration.parse(duration)

        // Format hours and minutes to always have two digits
        val hours = String.format("%02d", parsedDuration.toHours())
        val minutes = String.format("%02d", parsedDuration.toMinutes() % 60)
        Log.d(TAG,"duration $hours $minutes")

        return "${hours}h:${minutes}m"
    }

    private fun formatFirstToCapital(str: String): String {
        return str.trim().lowercase().replaceFirstChar { it.uppercase() }
    }

    fun formatDate(date: String): String {
        Log.d(TAG, "formatDate method invoked")
        val inputFormatter = DateTimeFormatter.ofPattern("EEE, dd MMMM", Locale.ENGLISH)
        val currentYear = LocalDate.now().year
        return try {
            // Parse the input date using MonthDay as it doesn't need the year
            val parsedDate = LocalDate.parse("$date $currentYear", DateTimeFormatter.ofPattern("EEE, dd MMMM yyyy", Locale.ENGLISH))
            val outputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
            val formattedDate = outputFormatter.format(parsedDate)
            Log.d(TAG, "Formatted Date: $formattedDate")
            formattedDate
        } catch (e: DateTimeParseException) {
            Log.e(TAG, "Error parsing date: ${e.message}")
            "" // or some default value
        }
    }

    //method to format number to 2 decimal places
    private fun formatNumber(numberString: String): String {
        Log.d(TAG, "formatNumber method invoked")
        val number = numberString.toDouble()
        val formatter = DecimalFormat("#,###")
        Log.d(TAG, "formated price ${formatter.format(number)}")
        return formatter.format(number)
    }


    fun setFlightOriginAndDestination(flightInformation: FlightInformation){
        _flightOriginAndDestination.value = flightInformation
    }


}