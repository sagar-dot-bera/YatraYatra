package com.example.yatrayatra.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.yatrayatra.R
import com.example.yatrayatra.model.Segment


class FlightReviewAdapter(
    val context: Context,
    private val flightSegmentsList: List<Segment>
) : RecyclerView.Adapter<FlightReviewAdapter.FlightReviewAdapter>() {

    class FlightReviewAdapter(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val airlineNameCodeFlightReview: TextView
        val arrivalTimeFlightReview: TextView
        val durationFlightReview: TextView
        val departureTimeFlightReview: TextView
        val flightDepartureCity: TextView
        val flightArrivalCity: TextView
        val flightDepartureTerminal: TextView
        val flightArrivalTerminal: TextView

        init {
            airlineNameCodeFlightReview =
                itemView.findViewById(R.id.flight_review_airline_name_and_code_text_view)
            arrivalTimeFlightReview = itemView.findViewById(R.id.flight_review_arrival_text_view)
            durationFlightReview =
                itemView.findViewById(R.id.flight_review_total_duration_text_view)
            flightDepartureCity =
                itemView.findViewById(R.id.flight_review_departure_airport_name_text_view)
            flightArrivalCity = itemView.findViewById(R.id.flight_review_arrival_airport_text_view)
            flightArrivalTerminal = itemView.findViewById(R.id.arrival_terminal)
            flightDepartureTerminal = itemView.findViewById(R.id.departure_terminal)
            departureTimeFlightReview =
                itemView.findViewById(R.id.flight_review_departure_text_view)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FlightReviewAdapter {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.flight_review_item_layout, parent, false)

        return FlightReviewAdapter(view)
    }

    override fun getItemCount(): Int {
        return flightSegmentsList.size
    }

    override fun onBindViewHolder(holder: FlightReviewAdapter, position: Int) {
        holder.durationFlightReview.text = flightSegmentsList[position].duration
        holder.flightDepartureCity.text = flightSegmentsList[position].departure.iataCode
        holder.departureTimeFlightReview.text = flightSegmentsList[position].departure.atTime
        holder.arrivalTimeFlightReview.text = flightSegmentsList[position].arrival.atTime
        holder.flightArrivalCity.text = flightSegmentsList[position].arrival.iataCode
        holder.flightArrivalTerminal.text = flightSegmentsList[position].arrival.terminal.plus(" terminal")
        holder.flightDepartureTerminal.text = flightSegmentsList[position].departure.terminal.plus(" terminal")
        holder.airlineNameCodeFlightReview.text =
            flightSegmentsList[position].carrierInfo.carrierName

    }


}