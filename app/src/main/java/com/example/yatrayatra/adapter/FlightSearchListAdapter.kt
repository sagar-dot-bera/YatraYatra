package com.example.yatrayatra.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.yatrayatra.R
import com.example.yatrayatra.model.FlightSearch


class FlightSearchListAdapter(
    val context: Context,
    private val flightList: List<FlightSearch>,
    val listener: OnItemClickListener
) : RecyclerView.Adapter<FlightSearchListAdapter.FlightSearchListViewHolder>()  {
    inner class FlightSearchListViewHolder(val itemView: View) : RecyclerView.ViewHolder(itemView),View.OnClickListener{
        val departureTextView: TextView = itemView.findViewById(R.id.departure_text_view)
        val arrivalTextView: TextView = itemView.findViewById(R.id.arrival_text_view)
        val departureAirportCode: TextView = itemView.findViewById(R.id.departure_airport_code_text_view)
        val arrivalAirportCode: TextView = itemView.findViewById(R.id.arrival_airport_code_text_view)
        val durationTextView: TextView = itemView.findViewById(R.id.total_duration_text_view)
        val stopTextView: TextView = itemView.findViewById(R.id.stop_text_view)
        val priceTextView: TextView = itemView.findViewById(R.id.flight_price)
        val carrierNameTextView: TextView = itemView.findViewById(R.id.airline_name_and_code_text_view)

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

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FlightSearchListViewHolder {
        val view =
            LayoutInflater.from(parent.context).inflate(R.layout.flight_item_layout, parent, false)

        return FlightSearchListViewHolder(view)
    }

    override fun getItemCount(): Int {
        return flightList.size
    }

    override fun onBindViewHolder(holder: FlightSearchListViewHolder, position: Int) {
        //accessing the data from the list
        //getting departure and arrival time from the first and last segment of current flight object
        holder.departureTextView.text =
            flightList[position].itineraries.segments[0].departure.atTime
        holder.arrivalTextView.text =
            flightList[position].itineraries.segments.last().arrival.atTime
        //getting departure and arrival airport code from flight list
        holder.departureAirportCode.text =
            flightList[position].itineraries.segments[0].departure.iataCode
        holder.arrivalAirportCode.text =
            flightList[position].itineraries.segments.last().arrival.iataCode
        //getting duration from flight list object
        holder.durationTextView.text = flightList[position].itineraries.durations
        //setting number of stops in flight
        holder.stopTextView.text = (flightList[position].itineraries.segments.size - 1).toString().plus(" stop")
        holder.carrierNameTextView.text = flightList[position].carrierName.carrierName
        holder.priceTextView.text = flightList[position].price.grandTotal.plus(" Rs")


    }

    interface OnItemClickListener {
        fun onItemClick(position: Int)

    }
}