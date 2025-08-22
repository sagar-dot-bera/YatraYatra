package com.example.yatrayatra

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.yatrayatra.adapter.CityAndAirportAdapter
import com.example.yatrayatra.databinding.FragmentFlightOriginAndDestinationBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class FlightOriginAndDestinationFragment : Fragment(), CityAndAirportAdapter.OnItemClickListener {

    private val viewModel: FlightOriginAndDestinationViewModel by activityViewModels<FlightOriginAndDestinationViewModel>()// reference to view model
    private val TAG = "FlightOriginAndDestinationFragment"

    private lateinit var binding: FragmentFlightOriginAndDestinationBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = DataBindingUtil.inflate(
            inflater,
            R.layout.fragment_flight_origin_and_destination,
            container,
            false
        )

        binding.lifecycleOwner = this
        binding.flightOriginAndDestinationViewmodel = viewModel
        val view = binding.root
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        //event to set up back buttons
        val onBackPressed = object : OnBackPressedCallback(true) {

            override fun handleOnBackPressed() {
                Log.d("FlightOriginAndDestinationFragment", "on back pressed invoked")
                if (viewModel.isAirportNameCorrect.value == true) {
                    val airPortData: Bundle = Bundle()
                    airPortData.putString(
                        "originAirportCodeAndName",
                        viewModel.originSearchText.value
                    )
                    Log.d(
                        "FlightOriginAndDestinationFragment",
                        "onViewCreated: ${viewModel.originSearchText.value}"
                    )
                    airPortData.putString(
                        "destinationAirportCodeAndName",
                        viewModel.destinationSearchText.value
                    )
                    Log.d(
                        "FlightOriginAndDestinationFragment",
                        "onViewCreated: ${viewModel.destinationSearchText.value}"
                    )
                    parentFragmentManager.setFragmentResult("originAndDestination", airPortData)
                    findNavController().popBackStack()

                } else {
                    findNavController().popBackStack()
                }

            }

        }

        //handling back button press
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner,onBackPressed)


        //setting up user input text
        binding.originDestinationBackArrow.setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }

        //method call to get access token
        if (viewModel._token.value == null) {
           lifecycleScope.launch(Dispatchers.IO) {
               viewModel.getToken(
                   clientId = getString(R.string.client_id),
                   clientSecret = getString(R.string.client_secret),
                   tokenUrl = getString(R.string.token_url)
               )
           }
        }

        //observer for request from server response
        viewModel.requestResponse.observe(viewLifecycleOwner) {
            Log.d("FlightOriginAndDestinationFragment", it)

        }

        //observe for flight origin text box
        viewModel.originSearchText.observe(viewLifecycleOwner) {
            viewModel.isAirportNameValid()
            Log.d("FlightOriginAndDestinationFragment", "search text changed $it")
            if (it.length == 3) {
                binding.cityRecyclerView.adapter = null
                binding.flightCitySearchProgressCardView.visibility = View.VISIBLE
                lifecycleScope.launch(Dispatchers.IO) {
                    viewModel.makeAuthenticatedCall(
                        viewModel.token.value!!,
                        getString(R.string.city_search_api_url, it),
                        search = it
                    )
                }

            }
        }

        //observer for flight destination text box
        viewModel.destinationSearchText.observe(viewLifecycleOwner) {
            viewModel.isAirportNameValid()
            Log.d("FlightOriginAndDestinationFragment", "search text changed $it")
            if (it.length == 3) {
                binding.flightCitySearchProgressCardView.visibility = View.VISIBLE
                binding.cityRecyclerView.adapter = null
                lifecycleScope.launch(Dispatchers.IO) {
                    viewModel.makeAuthenticatedCall(
                        viewModel.token.value!!,
                        getString(R.string.city_search_api_url, it),
                        search = it
                    )
                }
            }

        }

        //observer to cityList displayed to user based on search
        viewModel.cityList.observe(viewLifecycleOwner) {
            binding.flightCitySearchProgressCardView.visibility = View.GONE
            binding.cityRecyclerView.visibility = View.VISIBLE
            Log.d("FlightOriginAndDestinationFragment", "city list changed")
            Log.d("FlightOriginAndDestinationFragment", it.toString())
            val cityAndAirportAdapter = CityAndAirportAdapter(requireActivity(), it, this)
            binding.cityRecyclerView.adapter = cityAndAirportAdapter
        }


    }

    //listener to recycler view item click
    override fun onItemClick(position: Int) {
        Log.d("FlightOriginAndDestinationFragment", "onItemClick: $position")
        if (binding.originCityTextInputEditText.hasFocus()) {
            viewModel.setOriginSearchText(
                getString(
                    R.string.airport_name,
                    viewModel.cityList.value!![position].airportCode,
                    viewModel.cityList.value!![position].cityName
                )
            )
        }

        if (binding.destinationCityInputEditText.hasFocus()) {
            viewModel.setDestinationSearchText(
                getString(
                    R.string.airport_name,
                    viewModel.cityList.value!![position].airportCode,
                    viewModel.cityList.value!![position].cityName
                )
            )
        }
    }


}