package com.example.yatrayatra.adapter

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.yatrayatra.R

class PlacesImageAdapter(
    private val imageList: List<String>
) : RecyclerView.Adapter<PlacesImageAdapter.PlaceImageViewHolder>() {

    inner class PlaceImageViewHolder(val itemView: View) : RecyclerView.ViewHolder(itemView) {
        val placeImage: ImageView = itemView.findViewById<ImageView>(R.id.do_place_image_view)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PlaceImageViewHolder {
        val view =
            LayoutInflater.from(parent.context).inflate(R.layout.do_place_images, parent, false)
        return PlaceImageViewHolder(view)

    }

    override fun getItemCount(): Int {
        return  imageList.size
    }

    override fun onBindViewHolder(holder: PlaceImageViewHolder, position: Int) {

        Glide.with(holder.placeImage).asDrawable().load(Uri.parse(imageList[position])).into(holder.placeImage)
    }
}
