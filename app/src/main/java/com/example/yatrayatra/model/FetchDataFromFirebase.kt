package com.example.yatrayatra.model

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.tasks.await

//this class will we used to fetch data from database in case api return a failure
class FetchDataFromFirebase {
    private final val TAG = "FetchDataFromFirebase"

    //method to fetch flight data from database
    suspend fun fetchFlightOriginAndDestinationData(query: String): MutableList<City> {
        return try {
            //fetch matching cities from database
            val firstCharToUpper = query.replaceFirstChar { it.uppercase() }

            val snapshot = Firebase.firestore.collection("Cities")
                .whereGreaterThanOrEqualTo("cityName", firstCharToUpper)       // Start of the range
                .whereLessThan(
                    "cityName",
                    firstCharToUpper + "\uf8ff"
                )                // End of the range
                .get()
                .await()
            Log.d(
                TAG,
                "fetchFlightOriginAndDestinationData: ${
                    snapshot.toObjects(City::class.java).toString()
                }"
            )
            //convert snapshot to list of City objects
            snapshot.toObjects(City::class.java)
        } catch (ex: Exception) {
            Log.d(TAG, "unable to fetch city data")
            emptyList<City>().toMutableList()
        }
    }

    //method to fetch data from database based on origin and destination
    suspend fun fetchFlightSearchData(
        origin: String,
        destination: String
    ): MutableList<FlightSearch> {
        return try {
            val snapshot = Firebase.firestore.collection("Flights").get().await()

            //filter flights received from database based on origin and destination
            val flightList = mutableListOf<FlightSearch>()
            for (document in snapshot) {
                val flightSearch = document.toObject(FlightSearch::class.java)
                if (flightSearch.itineraries.segments[0].departure.iataCode == origin && flightSearch.itineraries.segments.last().arrival.iataCode == destination) {
                    flightList.add(flightSearch)
                    if (flightList.size > 20) {
                        break
                    }
                }
            }
            //return a list of flight search objects
            flightList
        } catch (ex: Exception) {
            emptyList<FlightSearch>().toMutableList()
        }
    }

    //method to fetch hotel city data from database
    suspend fun fetchHotelCity(query: String): List<HotelCity> {
        return try {
            //fetch matching cities from database
            val firstCharToUpper = query.replaceFirstChar { it.uppercase() }

            val snapshot = Firebase.firestore.collection("hotelCities")
                .whereGreaterThanOrEqualTo("cityName", firstCharToUpper)       // Start of the range
                .whereLessThan(
                    "cityName",
                    firstCharToUpper + "\uf8ff"
                )                // End of the range
                .get()
                .await()

            Log.d(TAG, "fetchHotelCity: $snapshot")
            snapshot.toObjects(HotelCity::class.java)

        } catch (ex: Exception) {
            Log.d(TAG, "unable to fetch city data")
            emptyList()
        }
    }

    //method to fetch hotel data from database
    suspend fun fetchHotelData(query: String): List<Hotel> {
        return try {
            //fetch matching hotels from database
            val snapshot = Firebase.firestore.collection("Hotels").whereEqualTo("city", query).get()
                .await()
            //convert snapshot to list of Hotel objects
            Log.d(TAG, "fetchHotelData: $snapshot")
            snapshot.toObjects(Hotel::class.java)
        } catch (ex: Exception) {
            Log.d(TAG, "unable to fetch hotel data")
            emptyList()
        }
    }


    //method to get place description from database

    suspend fun fetchPlaceDescription(query: String): PlaceDescription? {
        return try {
            //fetch matching place description from database
            val snapshot =
                Firebase.firestore.collection("placeDescription").whereEqualTo("placeName", query)
                    .get()
                    .await()
            snapshot.toObjects(PlaceDescription::class.java)[0]
        } catch (ex: Exception) {
            Log.d(TAG, "unable to fetch place description")
            PlaceDescription()
        }
    }


    suspend fun fetchExploreCities(query: String): List<ExploreCity> {
        return try {
            val snapshot = Firebase.firestore.collection(query).get().await()
            snapshot.toObjects(ExploreCity::class.java)
        } catch (ex: Exception) {
            Log.d(TAG, "unable to fetch explore cities")
            emptyList()
        }
    }

}