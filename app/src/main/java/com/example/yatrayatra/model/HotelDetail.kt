package com.example.yatrayatra.model

data class HotelDetail(
    val hotelId: String = "",
    val rating: String = "",
    val numberOfReviews: String = "",
    val overAllRating: String = "",
    val sentiment: Sentiment
)

data class Sentiment(val sleepQuality: String = "",
    val service: String = "",
    val roomComforts: String = "",
    val catering: String = "",
    val location: String = "",
    val internet: String = "",
    val valueForMoney: String = "",
    val facilities: String = "",)


