package com.example.yatrayatra.model

import android.util.Log
import androidx.room.util.copy
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore

class BookFlightTicket {
    private val flightdb = Firebase.firestore // reference to firestore database
    private val currentUser = Firebase.auth.currentUser // reference to current singed in user
    private val TAG = "BookFlightTicket" // tag to be used with logging statements

    //method to add user flight detail to database
    fun bookFlightTicket(flightBook: FlightBook) {
        Log.d(TAG, "bookFlightTicket: $flightBook")
        //check if current user is not null
        if (currentUser != null) {
            //check if user email is not null
            if (currentUser.email != null) {
                //adding data to booking sub collection of user document in database
                flightdb.collection("users").document(currentUser.email!!).collection("bookings")
                    .add(flightBook)
                    .addOnSuccessListener { docRef ->
                        docRef.update("bookingId", docRef.id).addOnSuccessListener {
                            Log.d(TAG, "booking id added successfully")
                        }
                    }
                    .addOnFailureListener {
                        Log.d(TAG, "bookFlightTicket: Failure")
                    }
            }

        }
    }

    fun cancelFlightBooking(flightBook: FlightBook) {
        if (currentUser != null) {
            if (currentUser.email != null) {
                flightdb.collection("users").document(currentUser.email!!).collection("bookings")
                    .document(flightBook.bookingId!!).delete().addOnSuccessListener {
                        Log.d(TAG, "document deleted successfully")
                    }.addOnFailureListener {
                        Log.d(TAG,"cannot delete document")
                    }
            }

        }
    }

    fun fetchBooking(userId: String,onResult: (List<FlightBook>) -> Unit,onError: (Exception) -> Unit){
        if(currentUser != null){
            val bookingsRef = flightdb.collection("users").document(userId).collection("bookings")

            bookingsRef.get().addOnSuccessListener {
                val bookings = mutableListOf<FlightBook>();
                for(document in it){
                    val booking = document.toObject(FlightBook::class.java).copy(bookingId = document.id)
                    bookings.add(booking)
                }
                onResult(bookings)
            }.addOnFailureListener{
                Log.d(TAG,"failure in fetching data")
                Log.d(TAG,it.message.toString())
                onError(it)
            }

        }
    }


}