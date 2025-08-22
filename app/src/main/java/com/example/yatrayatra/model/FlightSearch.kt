package com.example.yatrayatra.model

// Data class for representing a flight search
data class FlightSearch(
    val itineraries: Itineraries = Itineraries(), // Default value as an empty instance
    val price: Price = Price(), // Default value as an empty instance
    val carrierName: CarrierInfo = CarrierInfo(), // Default value as an empty instance
    var flightInformation: FlightInformation = FlightInformation()
)

data class FlightInformation(
    val dateOfFlight: String = "", // Default value is an empty string
    val fromCity: String = "",
    val toCity: String = "",
    val travellerClass: String = "",
    val travellerCount: String = ""
)

// Data class for airport information
data class AirPortInfo(
    val iataCode: String = "", // Default value is an empty string
    val terminal: String = "", // Default value is an empty string
    val atTime: String = "" ,// Default value is an empty string
)

// Data class for price details
data class Price(
    val currency: String = "", // Default value is an empty string
    val total: String = "", // Default value is an empty string
    val base: String = "", // Default value is an empty string
    val fees: MutableList<String> = mutableListOf(), // Default value is an empty list
    val grandTotal: String = "" // Default value is an empty string
)

// Data class for fees
data class Fees(
    val amount: String = "", // Default value is an empty string
    val type: String = "" // Default value is an empty string
)

// Data class for carrier information
data class CarrierInfo(
    val carrierCode: String = "", // Default value is an empty string
    val carrierName: String = "" // Default value is an empty string
)

// Data class for operating information
data class Operating(
    val carrierCode: String = "" // Default value is an empty string
)

// Data class for flight segments
data class Segment(
    val departure: AirPortInfo = AirPortInfo(), // Default value as an empty instance
    val arrival: AirPortInfo = AirPortInfo(), // Default value as an empty instance
    val carrierCode: String = "", // Default value is an empty string
    val aircraftCode: String = "", // Default value is an empty string
    val duration: String = "", // Default value is an empty string
    val carrierInfo: CarrierInfo = CarrierInfo() // Default value as an empty instance
)

// Data class for itineraries
data class Itineraries(
    val durations: String = "", // Default value is an empty string
    val segments: List<Segment> = emptyList() // Default value is an empty list
)
