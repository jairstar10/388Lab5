package com.codepath.campgrounds

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide

const val CAMPGROUND_EXTRA = "CAMPGROUND_EXTRA"

class DetailActivity : AppCompatActivity() {

    private lateinit var campgroundNameTV: TextView
    private lateinit var campgroundDescriptionTV: TextView
    private lateinit var campgroundLatLongTV: TextView
    private lateinit var campgroundImageIV: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)

        // Find views
        campgroundNameTV = findViewById(R.id.campgroundName)
        campgroundDescriptionTV = findViewById(R.id.campgroundDescription)
        campgroundLatLongTV = findViewById(R.id.campgroundLocation)
        campgroundImageIV = findViewById(R.id.campgroundImage)

        // Get the Campground object as Parcelable
        val campground = intent.getParcelableExtra<Campground>(CAMPGROUND_EXTRA)

        if (campground != null) {
            campgroundNameTV.text = campground.name ?: "No Name"
            campgroundDescriptionTV.text = campground.description ?: "No Description"
            campgroundLatLongTV.text = campground.latLong ?: "No Location"

            // Load image using Glide
            Glide.with(this)
                .load(campground.imageUrl)
                .into(campgroundImageIV)
        } else {
            // Optional: show a message if campground is null
            campgroundNameTV.text = "No campground data"
        }
    }
}


