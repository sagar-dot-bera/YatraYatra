package com.example.yatrayatra

import androidx.fragment.app.viewModels
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.yatrayatra.databinding.FragmentBookFlightBinding
import com.example.yatrayatra.databinding.FragmentBookedFlightTicketBinding
import com.example.yatrayatra.model.BookFlightTicket
import com.example.yatrayatra.model.FlightBook
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.dialog.MaterialDialogs

class BookedFlightTicketFragment : Fragment() {

    companion object {
        fun newInstance() = BookedFlightTicketFragment()
    }

    private val viewModel: BookedFlightTicketViewModel by viewModels() // reference to view model
    private val ticketFragmentViewModel: BookingViewModel by activityViewModels()
    private lateinit var binding: FragmentBookedFlightTicketBinding //binding reference
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // TODO: Use the ViewModel
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = DataBindingUtil.inflate(inflater,R.layout.fragment_booked_flight_ticket,container,false)
        binding.lifecycleOwner = this
        binding.viewmodel = viewModel
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val position = arguments?.getInt("position")

        //setting ticket information
        if(position != null){
            viewModel.setBookedFlightTickets(ticketFragmentViewModel.booking.value!![position])
        }

        //setting observer to update ticket information
        viewModel.bookedFlightTicket.observe(viewLifecycleOwner){
            setTicketInformation(it)
        }

        //setting up cancel ticket button
        binding.cancelTicketButton.setOnClickListener {
            //dialog to ask user if they want to cancel ticket
            MaterialAlertDialogBuilder(requireContext()).setTitle("Cancel Ticket")
                .setMessage("Are you sure you want to cancel this ticket?")
                .setPositiveButton("Yes") { dialog, _ ->
                    viewModel.cancelTicket(viewModel.bookedFlightTicket.value!!)
                    dialog.dismiss()
                    findNavController().popBackStack()
                }.setNegativeButton("No") { dialog, _ ->
                    dialog.dismiss()
                }
                .show()
        }

    }



   //a setter method to set ticket details in view
    private  fun setTicketInformation(ticketDetails: FlightBook){
        binding.flightTicketAirlineName.text = ticketDetails.flightDetail.carrierName.carrierName
        binding.flightTicketGrandTotal.text = ticketDetails.flightDetail.price.grandTotal
        binding.flightTicketFromCityCodeTextView.text = ticketDetails.flightDetail.itineraries.segments[0].departure.iataCode
        binding.flightTicketFromCityName.text = ticketDetails.flightDetail.flightInformation.fromCity
        binding.flightTicketToCityCodeTextView.text = ticketDetails.flightDetail.itineraries.segments[ticketDetails.flightDetail.itineraries.segments.size - 1].arrival.iataCode
        binding.flightTicketToCityName.text = ticketDetails.flightDetail.flightInformation.toCity
        binding.numberOfStopCount.text = (ticketDetails.flightDetail.itineraries.segments.size - 1).toString()
        binding.durationOfFlight.text = ticketDetails.flightDetail.itineraries.durations
        binding.departureTime.text = ticketDetails.flightDetail.itineraries.segments[0].departure.atTime
        binding.arrivalTime.text = ticketDetails.flightDetail.itineraries.segments[ticketDetails.flightDetail.itineraries.segments.size - 1].arrival.atTime
        binding.className.text = ticketDetails.flightDetail.flightInformation.travellerClass
        binding.PaymentStatus.text = ticketDetails.billingDetail.paymentDetail.paymentStatus
        binding.billingDate.text = ticketDetails.billingDetail.billingDate
    }





}