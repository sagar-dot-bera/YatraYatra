package com.example.yatrayatra.model

import android.util.Log
import okhttp3.Call
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import okio.IOException
import org.json.JSONObject

class ApiService {
    private val client = OkHttpClient()
    private val loggingInterceptor = HttpLoggingInterceptor()
    private val TAG = "ApiService"

    //method to get the token
    fun getAccessToken(
        clientId: String,
        clientSecret: String,
        tokenUrl: String,
        callback: (String?) -> Unit
    ) {

        val fromBodyString =
            "grant_type=client_credentials&client_id=${clientId}&client_secret=${clientSecret}"
        val formBody = fromBodyString
            .toRequestBody("application/x-www-form-urlencoded".toMediaTypeOrNull())

        loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY)


        val request = okhttp3.Request.Builder()
            .url(tokenUrl)
            .post(formBody)
            .header("Content-Type", "application/x-www-form-urlencoded")
            .build()

        Log.d(TAG, "tokenUrl: ${request.url}")
        Log.d(TAG, "formBody: $formBody")
        Log.d(TAG, "header: ${request.headers}")

        client.newCall(request).enqueue(object : okhttp3.Callback {
            override fun onFailure(call: okhttp3.Call, e: IOException) {
                e.printStackTrace()
                Log.e(TAG, "Failed to get access token: ${e.message}")
                callback(null)
            }

            override fun onResponse(call: Call, response: Response) {
                response.use {
                    if (!response.isSuccessful) {
                        Log.e(TAG, "Failed to get access token: ${response.message}")
                        callback(null)
                        return
                    }
                    val responseBody = response.body?.string()
                    val accessToken =
                        responseBody?.let { it1 -> JSONObject(it1).getString("access_token") }
                    Log.d(TAG, "accessToken + $accessToken")
                    callback(accessToken)

                }
            }
        })

    }

    //a common method to make api call
    //it accepts a parameter called requestUrl ,accessToken and callback
    fun makeRequest(requestUrl: String, accessToken: String, onResult: (String?) -> Unit,onFailure:()->Unit) {
        Log.d(TAG, "makeRequest invoked")
        Log.d(TAG, "requestUrl: $requestUrl")
        Log.d(TAG, "accessToken: $accessToken")



        val request = okhttp3.Request.Builder()
            .url(requestUrl)
            .addHeader("accept", "application/vnd.amadeus+json")
            .addHeader("Authorization", "Bearer $accessToken")
            .build()


        client.newCall(request).enqueue(object : okhttp3.Callback {
            override fun onFailure(call: Call, e: IOException) {
                e.printStackTrace()
                Log.e(TAG, "Failed to make request: ${e.message}")
                onFailure()
            }

            override fun onResponse(call: Call, response: Response) {
                if (!response.isSuccessful) {
                    Log.e(TAG, "Failed to make request: ${response.message}")
                    onFailure()
                    return
                }

                val responseBody = response.body?.string()
                Log.d(TAG, "responseBody: $responseBody")
                onResult(responseBody)
            }
        })
    }

    fun makeRequestToPixels(requestUrl: String, apiKey: String, callback: (String?) -> Unit) {
        Log.d(TAG, "makeRequestToPixels invoked")
        Log.d(TAG, "requestUrl: $requestUrl")

        val request = okhttp3.Request.Builder()
            .url(requestUrl)
            .header("Authorization", apiKey)
            .build()
        val loggingInterceptor = HttpLoggingInterceptor()
        loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY)
        val pixelClient = OkHttpClient.Builder()
            .protocols(listOf(Protocol.HTTP_1_1))
            .addInterceptor(loggingInterceptor)
            .build()

        pixelClient.newCall(request).enqueue(object : okhttp3.Callback {
            override fun onFailure(call: Call, e: java.io.IOException) {
                Log.d("ApiService", "onFailure:${e.message}")
            }

            override fun onResponse(call: Call, response: Response) {
                if (!response.isSuccessful) {
                    Log.d("ApiService", "onResponse: ${response.message}")
                    return
                }


                Log.d("ApiService", "onResponse")
                val responseBody = response.body?.string()
                Log.d("ApiService", "responseBody:$responseBody")
                callback(responseBody)
            }
        })

    }

    fun makePixelRequestForExplore(
        requestUrl: String,
        apiKey: String,
        onResult: (List<Photo>) -> Unit
    ) {
        Log.d(TAG, "makeRequestToPixels invoked")
        makeRequestToPixels(requestUrl = requestUrl, apiKey = apiKey) { response ->
            if (response != null) {
                val photoList = mutableListOf<Photo>()
                try {

                    Log.d("Response", response.toString())
                    val photoResponse = JSONObject(response)
                    Log.d(TAG, "makePixelsRequest: $photoResponse")
                    val photosArray = photoResponse.getJSONArray("photos")
                    Log.d(TAG, "photosArray: ${photosArray.length()}")
                    for (i in 0 until photosArray.length()) {
                        Log.d(TAG, "makePixelsRequest: $i")
                        val photoJson = photosArray.getJSONObject(i)

                        val url = if (photoJson.has("url")) {
                            photoJson.getString("url")
                        } else {
                            "NaN"
                        }
                        Log.d(TAG, "url: $url")
                        val photoSrc = photoJson.getJSONObject("src")
                        Log.d(TAG, "url landScape: $photoSrc")
                        val landscape = photoSrc.getString("landscape")
                        Log.d(TAG, "url: $landscape")
                        val portrait = photoSrc.getString("portrait")
                        Log.d(TAG, "url: $portrait")


                        photoList.add(Photo(url, landscape, portrait))
                        Log.d(TAG, "photo added")

                    }
                    onResult(photoList)


                } catch (ex: Exception) {
                    ex.printStackTrace()
                }

            }


        }
    }
}



