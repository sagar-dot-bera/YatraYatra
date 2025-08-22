package com.example.yatrayatra

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.yatrayatra.adapter.FlightSearchListAdapter
import com.example.yatrayatra.databinding.FragmentFlightListfragmentBinding
import com.example.yatrayatra.model.FlightInformation
import java.util.Locale

class FlightListfragment : Fragment(), FlightSearchListAdapter.OnItemClickListener {

    companion object {
        fun newInstance() = FlightListfragment()
    }


    private val bookFlightViewModel: BookFlightViewModel by activityViewModels()
    private val viewModel: FlightListfragmentViewModel by activityViewModels()
    private val travellerAndClassViewModel: TravellerAndClassViewModel by activityViewModels()
    private lateinit var binding: FragmentFlightListfragmentBinding
    val TAG = "flightListFragment"
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // TODO: Use the ViewModel
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = DataBindingUtil.inflate(
            inflater,
            R.layout.fragment_flight_listfragment,
            container,
            false
        )
        binding.lifecycleOwner = this
        binding.flightListfragmentViewmodel = viewModel
        binding.bookFlightViewModel = bookFlightViewModel
        binding.travellerClassViewmodel = travellerAndClassViewModel
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        //setting flight origin and destination information in flight search result
        val flightInformation = FlightInformation(
            dateOfFlight = bookFlightViewModel.flightBookingData.value.toString(),
            fromCity = bookFlightViewModel.fromCity.value!!,
            toCity = bookFlightViewModel.toCity.value!!,
            travellerClass = travellerAndClassViewModel.travellerClass.value!!,
            travellerCount = travellerAndClassViewModel.totalTravellerCount.value!!.toString()
        )

        viewModel.setFlightOriginAndDestination(flightInformation)

        viewModel.getAccessToken(
            tokenUrl = getString(R.string.token_url),
            clientSecret = getString(R.string.client_secret),
            clientId = getString(R.string.client_id)
        )


        val requestUrl = createApiRequestUrl(
            origin = bookFlightViewModel.fromCityCode.value!!,
            destination = bookFlightViewModel.toCityCode.value!!,
            date = viewModel.formatDate(bookFlightViewModel.flightBookingData.value.toString()),
            adult = travellerAndClassViewModel.adultTravellerCount.value.toString(),
            child = travellerAndClassViewModel.childrenTravellerCount.value.toString(),
            infants = travellerAndClassViewModel.infantTravellerCount.value.toString(),
            travelClass = travellerAndClassViewModel.travellerClass.value.toString().uppercase(
                Locale.ROOT
            )
        )
        Log.d(TAG, "request $requestUrl")
        viewModel.flightSearch.observe(viewLifecycleOwner) {
            Log.d(tag, "flight list ${it.toString()}")
            binding.flightSearchRecyclerView.visibility = View.VISIBLE
            binding.flightSearchLoadingLoader.visibility = View.GONE

            if(it.isEmpty()){
                binding.noFlightImageView.visibility = View.VISIBLE
            } else {
                val flightListAdapter = FlightSearchListAdapter(requireContext(), it, this)
                binding.flightSearchRecyclerView.adapter = flightListAdapter
            }
        }

        viewModel.authToken.observe(viewLifecycleOwner) {
            Log.d(TAG, "access token $it")
            viewModel.fetchFlightSearchList(
                accessToken = it,
                requestUrl = requestUrl,
                from = bookFlightViewModel.fromCityCode.value!!,
                to = bookFlightViewModel.toCityCode.value!!
            )
        }

        binding.backButton.setOnClickListener {
            findNavController().popBackStack()
        }
    }


    //function to create api request url
    private fun createApiRequestUrl(
        origin: String,
        destination: String,
        date: String,
        adult: String,
        child: String,
        infants: String,
        travelClass: String
    ): String {
        return getString(
            R.string.flight_search_api_endpoint_url,
            origin,
            destination,
            date,
            adult,
            child,
            infants,
            travelClass
        )
    }

    override fun onItemClick(position: Int) {
        val positionBundle = bundleOf("position" to position)
        findNavController().navigate(R.id.action_flightListfragment_to_flightReviewFragment,positionBundle)
    }
}