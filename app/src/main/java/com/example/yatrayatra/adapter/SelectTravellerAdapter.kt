package com.example.yatrayatra.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.yatrayatra.R
import com.google.android.material.card.MaterialCardView

class SelectTravellerAdapter(
    private val recyclerView: RecyclerView,
    private val listener: OnItemClickListener,
    private val numberList: Array<Int>
) : RecyclerView.Adapter<SelectTravellerAdapter.SelectTravellerViewHolder>(){

    inner class SelectTravellerViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView), View.OnClickListener {
        val numberTextView: TextView
        val cardView: MaterialCardView
        init {
            itemView.setOnClickListener(this)
            numberTextView = itemView.findViewById(R.id.number_of_traveler)
            cardView = itemView.findViewById(R.id.select_traveler_card_view)
        }

        override fun onClick(v: View?) {
            val position = bindingAdapterPosition
            if (position != RecyclerView.NO_POSITION) {
                listener.onItemClick(position,v!!,recyclerView )
            }
        }
    }
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): SelectTravellerAdapter.SelectTravellerViewHolder {
        val itemView = LayoutInflater.from(parent.context).inflate(R.layout.selected_number_of_traveler, parent, false)
        val selectTravellerViewHolder = SelectTravellerViewHolder(itemView)
        return selectTravellerViewHolder
    }


    override fun onBindViewHolder(holder: SelectTravellerAdapter.SelectTravellerViewHolder, position: Int) {
        holder.numberTextView.text = numberList[position].toString()
    }

    override fun getItemCount(): Int {
        return numberList.size
    }

    interface OnItemClickListener{
        fun onItemClick(position: Int,view: View,recyclerView: RecyclerView)
    }

}

