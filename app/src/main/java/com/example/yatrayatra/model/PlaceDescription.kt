package com.example.yatrayatra.model

data class PlaceDescription(
    val placeImages: List<String> = listOf(),
    val placeName: String = "",
    val aboutPlace: String = "",
    val doAboutPlaceImages: List<String> = listOf(),
    val doAboutPlaceName: List<String> = listOf()
) {

}