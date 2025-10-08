package com.codepath.campgrounds

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class CampgroundAdapter(
    private val campgrounds: List<Campground>
) : RecyclerView.Adapter<CampgroundAdapter.ViewHolder>() {

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        private val nameTextView: TextView = itemView.findViewById(R.id.campgroundName)
        private val descriptionTextView: TextView = itemView.findViewById(R.id.campgroundDescription)
        private val locationTextView: TextView = itemView.findViewById(R.id.campgroundLocation)
        private val imageView: ImageView = itemView.findViewById(R.id.campgroundImage)

        fun bind(campground: Campground) {
            nameTextView.text = campground.name ?: "No Name"
            descriptionTextView.text = campground.description ?: "No Description"
            locationTextView.text = campground.latLong ?: "No Location"

            Glide.with(itemView.context)
                .load(campground.imageUrl)
                .into(imageView)

            itemView.setOnClickListener {
                val intent = Intent(itemView.context, DetailActivity::class.java)
                intent.putExtra(CAMPGROUND_EXTRA, campground)
                itemView.context.startActivity(intent)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_campground, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(campgrounds[position])
    }

    override fun getItemCount() = campgrounds.size
}
