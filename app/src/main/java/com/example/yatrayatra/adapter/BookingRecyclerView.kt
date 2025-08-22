package com.example.yatrayatra.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.yatrayatra.R
import com.example.yatrayatra.model.FlightBook
import com.example.yatrayatra.repository.FlightBookingRepository
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton

class BookingRecyclerAdapter(
    val context: Context,
    private val ticketList: List<FlightBook>,
    val listener: onItemClickListner

    ) : RecyclerView.Adapter<BookingRecyclerAdapter.BookingRecyclerViewHolder>() {
    inner class BookingRecyclerViewHolder(val itemView: View) : RecyclerView.ViewHolder(itemView),View.OnClickListener {
        val fromCity: TextView = itemView.findViewById(R.id.flight_ticket_from_sort_view_city_name)
        val toCity: TextView = itemView.findViewById(R.id.flight_ticket_sort_view_to_city_name)
        val airlineName: TextView = itemView.findViewById(R.id.flight_ticket_sort_view_airline_name)
        val price: TextView =
            itemView.findViewById(R.id.flight_ticket_from_sort_view_price_text_view)
        val toCityCode =
            itemView.findViewById<TextView>(R.id.flight_ticket_sort_view_to_city_code_text_view)
        val fromCityCode =
            itemView.findViewById<TextView>(R.id.flight_ticket_from_sort_view_city_code_text_view)
        val duration = itemView.findViewById<TextView>(R.id.flight_ticket_sort_view_duration)

        init {
            itemView.setOnClickListener(this)
        }

        override  fun onClick(v: View?) {
            val position = bindingAdapterPosition

            if (position != RecyclerView.NO_POSITION){
                listener.onItemClick(position)
            }
        }


    }

    val flightBookingRepository = FlightBookingRepository()// reference to delete booking

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookingRecyclerViewHolder {
        val view =
            LayoutInflater.from(parent.context)
                .inflate(R.layout.booked_ticket_layout, parent, false)

        return BookingRecyclerViewHolder(view)
    }

    override fun getItemCount(): Int {
        return ticketList.size
    }

    override fun onBindViewHolder(holder: BookingRecyclerViewHolder, position: Int) {
        //accessing the data from the list
        //getting departure and arrival time from the first and last segment of current flight object
        holder.fromCity.text = ticketList[position].flightDetail.flightInformation.fromCity
        holder.toCity.text = ticketList[position].flightDetail.flightInformation.toCity
        holder.airlineName.text = ticketList[position].flightDetail.carrierName.carrierName
        holder.toCityCode.text = ticketList[position].flightDetail.itineraries.segments.last().arrival.iataCode
        holder.fromCityCode.text = ticketList[position].flightDetail.itineraries.segments[0].departure.iataCode
        holder.price.text = ticketList[position].flightDetail.price.grandTotal.plus(" Rs")
        holder.duration.text = ticketList[position].flightDetail.itineraries.durations


    }

    interface onItemClickListner{
        fun onItemClick(position: Int)
    }

}
