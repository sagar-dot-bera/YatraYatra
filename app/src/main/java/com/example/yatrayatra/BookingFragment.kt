package com.example.yatrayatra

import androidx.fragment.app.viewModels
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.databinding.DataBindingComponent
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.yatrayatra.adapter.BookingRecyclerAdapter
import com.example.yatrayatra.databinding.FragmentBookingBinding
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BookingFragment : Fragment(), BookingRecyclerAdapter.onItemClickListner {

    companion object {
        fun newInstance() = BookingFragment()
    }

    private val viewModel: BookingViewModel by activityViewModels()
    private lateinit var binding: FragmentBookingBinding
    private val firebaseAuth = Firebase.auth
    private val currentUser = firebaseAuth.currentUser

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)


    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = DataBindingUtil.inflate(inflater,R.layout.fragment_booking,container,false)
        binding.lifecycleOwner = this

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

    }



    override fun onItemClick(position: Int) {
        val clickedTicketPosition = bundleOf("position" to position)

        findNavController().navigate(R.id.action_bookingFragment_to_bookedFlightTicketFragment,clickedTicketPosition)

    }

    override fun onStart() {
        super.onStart()
        if(currentUser != null){
           lifecycleScope.launch(Dispatchers.IO) {
               viewModel.fetchBooking(currentUser.email!!)
           }
        }

        viewModel.booking.observe(viewLifecycleOwner){
            if(it.isEmpty()){
                binding.bookingLoadingLoader.visibility = View.GONE
                binding.noDataImageView.visibility = View.VISIBLE
            } else {
                binding.bookingLoadingLoader.visibility = View.GONE
                binding.bookingRecyclerView.visibility = View.VISIBLE
                val bookingRecyclerAdapter = BookingRecyclerAdapter(requireContext(),it,this)
                binding.bookingRecyclerView.adapter = bookingRecyclerAdapter
            }
        }

        binding.bookingAppBar.setNavigationOnClickListener {
            findNavController().popBackStack()
        }

    }
}