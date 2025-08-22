package com.example.yatrayatra.repository

import com.example.yatrayatra.model.ApiService
import com.example.yatrayatra.model.Photo

class ApiRequestRepository(private val apiService: ApiService) {

    fun getOAuthToken(
        clientId: String,
        clientSecret: String,
        tokenUrl: String,
        callback: (String?) -> Unit
    ) {
        apiService.getAccessToken(
            clientId = clientId,
            clientSecret = clientSecret,
            callback = callback,
            tokenUrl = tokenUrl
        )
    }

    fun makeAuthRequest(requestUrl: String, token: String, onResult: (String?) -> Unit,onFailure: () -> Unit) {
        apiService.makeRequest(requestUrl = requestUrl, accessToken = token,onResult = onResult, onFailure = onFailure)
    }

    fun makeRequestToPixels(requestUrl: String,apiKey: String,callback: (String?) -> Unit){
        apiService.makeRequestToPixels(
            requestUrl =  requestUrl,
            apiKey = apiKey,
            callback = callback
        )
    }

    fun makeRequestForExplore(requestUrl: String,apiKey: String,onResult: (List<Photo>) -> Unit){
        apiService.makePixelRequestForExplore(
            requestUrl = requestUrl,
            apiKey = apiKey,
            onResult
        )
    }


}