package com.example.yatrayatra

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.coordinatorlayout.widget.CoordinatorLayout
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.yatrayatra.databinding.FragmentBookFlightBinding
import com.google.android.material.datepicker.CalendarConstraints
import com.google.android.material.datepicker.DateValidatorPointForward
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId


class BookFlightFragment : Fragment() {

    companion object {
        fun newInstance() = BookFlightFragment()
    }

    private val viewModel: BookFlightViewModel by activityViewModels()
    private val sharedViewModel: TravellerAndClassViewModel by activityViewModels()
    private lateinit var binding: FragmentBookFlightBinding
    private val TAG = "BookFlightFragment"
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // TODO: Use the ViewModel
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_book_flight, container, false)
        val view = binding.root

        binding.travellerViewModel = sharedViewModel
        binding.bookFlightViewModel = viewModel
        binding.lifecycleOwner = this
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        parentFragmentManager.setFragmentResultListener("originAndDestination", this) { _, bundle ->
            //receiving flight origin
            val flightOrigin = bundle.getString("originAirportCodeAndName")
            //receiving flight destinations
            Log.d(TAG, "onViewCreated: $flightOrigin")
            val flightDestination = bundle.getString("destinationAirportCodeAndName")
            Log.d(TAG, "onViewCreated: $flightDestination")
            //setting flight destinations and origin received from flight origin and destination fragment to the view model
            setFlightOriginDestination(flightOrigin!!,flightDestination!!)

        }


    }

    override fun onStart() {
        super.onStart()

        //setting click listener to the search button
        binding.flightSearchButton.setOnClickListener() {
            //check if flight origin and destination is selected and navigate to flight list fragment
            if (viewModel.toCityCode.value != "To" && viewModel.fromCityCode.value != "From"){
                findNavController().navigate(R.id.action_bookFlightFragment_to_flightListfragment)
            } else {
                //if flight origin and destination is not set
                val incorrectDetail: Snackbar = Snackbar.make(requireView(),"Please enter destination and origin to search flight",Snackbar.LENGTH_LONG)
                val snackBarView = incorrectDetail.view


                val params: CoordinatorLayout.LayoutParams = snackBarView.layoutParams as CoordinatorLayout.LayoutParams

                params.setMargins(
                    params.leftMargin,
                    params.topMargin,
                    params.rightMargin,
                    params.bottomMargin + 100

                )
                snackBarView.layoutParams = params
                incorrectDetail.show()
            }
        }

        //set click listener for date picker
        binding.pickDateLinearLayout.setOnClickListener {
            lifecycleScope.launch {
                pickDate()
            }
        }

        //click listener for flight origin and destination
        binding.flightToLayout.setOnClickListener {
            findNavController().navigate(R.id.action_bookFlightFragment_to_flightOriginAndDestinationFragment)
        }

        //click listener for flight origin and destination
        binding.flightFromLayout.setOnClickListener() {
            findNavController().navigate(R.id.action_bookFlightFragment_to_flightOriginAndDestinationFragment)
        }

        //click listener for travellers and class
        binding.travellerLinearLayout.setOnClickListener() {
            findNavController().navigate(R.id.action_bookFlightFragment_to_travellersAndClassFragment)
        }


    }

    //method to pick date
    private fun pickDate() {
        Log.d(TAG, "pick date invoked")

        //get current date to set as minimum date
        val calendarConstraints = CalendarConstraints.Builder()
            .setValidator(DateValidatorPointForward.now())

        val travelDatePicker =
            MaterialDatePicker.Builder.datePicker()
                .setTitleText("Select departure date")
                .setSelection(MaterialDatePicker.todayInUtcMilliseconds())
                .setPositiveButtonText("Done")
                .setNegativeButtonText("Cancel")
                .setCalendarConstraints(calendarConstraints.build())
                .build()


        travelDatePicker.addOnPositiveButtonClickListener {
            Log.d(TAG, "pickDate: user selected a date")
            val selectedDate = Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).toLocalDate()
            viewModel.setFlightBookingDate(selectedDate)
            Log.d(TAG, "pickDate: $selectedDate")

        }

        travelDatePicker.show(parentFragmentManager, "DATE_PICKER")

    }



    //sett up flight origin and destination method
    private fun setFlightOriginDestination(flightOrigin: String?,flightDestination: String?){
        if (flightOrigin != null && flightDestination != null) {
            viewModel.setFromCity(flightOrigin.substringAfter('-').trim())
            viewModel.setToCity(flightDestination.substringAfter('-').trim())
            viewModel.setFromCityCode(flightOrigin.substringBefore('-').trim())
            viewModel.setToCityCode(flightDestination.substringBefore('-').trim())
            Log.d(TAG, "onViewCreated: ${viewModel.fromCity.value}")
        }
    }





}