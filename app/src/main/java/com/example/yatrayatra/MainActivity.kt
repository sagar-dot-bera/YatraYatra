package com.example.yatrayatra

import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.example.yatrayatra.databinding.ActivityMainBinding
import com.example.yatrayatra.model.AirPortInfo
import com.example.yatrayatra.model.ApiService
import com.example.yatrayatra.model.CarrierInfo
import com.example.yatrayatra.model.City
import com.example.yatrayatra.model.ExploreCity
import com.example.yatrayatra.model.FlightSearch
import com.example.yatrayatra.model.Hotel
import com.example.yatrayatra.model.HotelCity
import com.example.yatrayatra.model.Itineraries
import com.example.yatrayatra.model.Photo
import com.example.yatrayatra.model.PlaceDescription
import com.example.yatrayatra.model.Price
import com.example.yatrayatra.model.Segment
import com.example.yatrayatra.repository.ApiRequestRepository
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore
import org.json.JSONObject
import kotlin.random.Random


class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController
    private val tag = "MainActivity"
    val TAG = "MainActivity"
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //enableEdgeToEdge()

        //set profile picture
        binding = DataBindingUtil.setContentView(this, R.layout.activity_main)
        binding.lifecycleOwner = this
        val view = binding.root;
        setContentView(view)

        //val windowInsetsController: WindowInsetsControllerCompat = WindowCompat.getInsetsController(window,window.decorView);
        //windowInsetsController.hide(WindowInsetsCompat.Type.systemBars());

        navController =
            NavHostFragment.findNavController(binding.fragmentContainerView2.getFragment())
        binding.exploreBottomNavigationMenu.setupWithNavController(navController)




    }

    override fun onStart() {
        super.onStart()

        navController.addOnDestinationChangedListener { _, destination, _ ->

            if (destination.id == R.id.signUpFragment) {
                binding.exploreBottomNavigationMenu.visibility = View.GONE
            } else if (destination.id == R.id.passwordResetFragment) {
                binding.exploreBottomNavigationMenu.visibility = View.GONE
            } else if (destination.id == R.id.loginWithEmailFragment) {
                binding.exploreBottomNavigationMenu.visibility = View.GONE
            } else if (destination.id == R.id.bookingFragment) {
                binding.exploreBottomNavigationMenu.visibility = View.GONE
            } else if (destination.id == R.id.bookingFragment) {
                binding.exploreBottomNavigationMenu.visibility = View.GONE
            } else if (destination.id == R.id.travellersAndClassFragment) {
                binding.exploreBottomNavigationMenu.visibility = View.GONE
            } else if (destination.id == R.id.billingFragment) {
                binding.exploreBottomNavigationMenu.visibility = View.GONE
            } else if (destination.id == R.id.flightOriginAndDestinationFragment) {
                binding.exploreBottomNavigationMenu.visibility = View.GONE
            } else if (destination.id == R.id.loginWithEmailFragment) {
                binding.exploreBottomNavigationMenu.visibility = View.GONE
            } else if (destination.id == R.id.flightReviewFragment) {
                binding.exploreBottomNavigationMenu.visibility = View.GONE
            } else if (destination.id == R.id.flightListfragment) {
                binding.exploreBottomNavigationMenu.visibility = View.GONE
            } else if (destination.id == R.id.profileFragment) {
                binding.exploreBottomNavigationMenu.visibility = View.GONE
            } else if (destination.id == R.id.loginSubFragment) {
                binding.exploreBottomNavigationMenu.visibility = View.GONE
            } else if (destination.id == R.id.placeDescriptionFragment) {
                binding.exploreBottomNavigationMenu.visibility = View.GONE
            } else {
                binding.exploreBottomNavigationMenu.visibility = View.VISIBLE
            }
        }
    }

}