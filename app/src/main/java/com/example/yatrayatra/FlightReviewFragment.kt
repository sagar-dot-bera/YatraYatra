package com.example.yatrayatra

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.yatrayatra.adapter.FlightReviewAdapter
import com.example.yatrayatra.databinding.FragmentFlightReviewBinding
import com.google.android.material.bottomnavigation.BottomNavigationView

class FlightReviewFragment : Fragment() {

    companion object {
        fun newInstance() = FlightReviewFragment()
    }

    private val viewModel: FlightReviewViewModel by activityViewModels()
    private val bookFlightViewModel: BookFlightViewModel by activityViewModels()
    private val flightListViewmodel: FlightListfragmentViewModel by activityViewModels()
    private val travellerAndClassViewModel: TravellerAndClassViewModel by activityViewModels()
    private lateinit var binding: FragmentFlightReviewBinding


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = DataBindingUtil.inflate(layoutInflater,R.layout.fragment_flight_review,container,false)
        binding.lifecycleOwner = this
        binding.flightReviewViewModel = viewModel
        binding.flightBookingViewModel = bookFlightViewModel

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val navbar = requireActivity().findViewById<BottomNavigationView>(R.id.explore_bottom_navigation_menu)
        navbar.visibility = View.GONE


        //setting position of click item in flight list
        viewModel.setPosition(arguments?.getInt("position") ?: 0)

        //set observer to viewmodel
        setUpObserver()

        binding.confirmButton.setOnClickListener{
            findNavController().navigate(R.id.action_flightReviewFragment_to_billingFragment)
        }



    }

    //set up date stop class text
    private fun setUpDateStopClassText(){
        val date = bookFlightViewModel.flightBookingData.value ?: "unknown value"

        val position = viewModel.position.value
        if(position == null){
            Log.d("FlightReviewFragment", "setUpDateStopClassText: invalid")
            return
        }


        val stop = (viewModel.flightDetails.value!!.itineraries.segments.size - 1).toString()
        val duration = viewModel.flightDetails.value!!.itineraries.durations
        val travellerClass = travellerAndClassViewModel.travellerClass.value

        binding.flightReviewTravelDataTextView.text = getString(R.string.flight_data_string,date,stop,duration,travellerClass)
    }

    //set up observer to viewmodel data fields
    private fun setUpObserver(){
        viewModel.position.observe(viewLifecycleOwner){
            viewModel.setFlightDetails(flightListViewmodel.flightSearch.value!![it])

        }

        viewModel.flightDetails.observe(viewLifecycleOwner){
            viewModel.setSegmentList(it.itineraries.segments)
        }

        viewModel.segmentList.observe(viewLifecycleOwner){
            val flightReviewAdapter = FlightReviewAdapter(requireContext(),it)

            binding.flightReviewRecyclerView.adapter = flightReviewAdapter
            setUpDateStopClassText()
            binding.flightGrandeTotal.text = viewModel.flightDetails.value!!.price.grandTotal
        }

    }




}