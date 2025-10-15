package com.codepath.campgrounds

import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.codepath.asynchttpclient.AsyncHttpClient
import com.codepath.asynchttpclient.callback.JsonHttpResponseHandler
import kotlinx.coroutines.Dispatchers.IO
import kotlinx.coroutines.launch
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import okhttp3.Headers
import org.json.JSONException

private const val TAG = "CampgroundsFragment"
private val PARKS_API_KEY = BuildConfig.API_KEY
private val CAMPGROUNDS_URL =
    "https://developer.nps.gov/api/v1/campgrounds?limit=50&api_key=${PARKS_API_KEY}"

class CampgroundsFragment : Fragment(R.layout.fragment_campgrounds) {

    private val campgrounds = mutableListOf<Campground>()
    private lateinit var campgroundAdapter: CampgroundAdapter
    private lateinit var campgroundsRecyclerView: RecyclerView

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        campgroundsRecyclerView = view.findViewById(R.id.campgrounds)
        campgroundAdapter = CampgroundAdapter(campgrounds)
        campgroundsRecyclerView.adapter = campgroundAdapter
        campgroundsRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        campgroundsRecyclerView.addItemDecoration(
            DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL)
        )

        // Load from database
        lifecycleScope.launch {
            (requireActivity().application as CampgroundApplication).db.campgroundDao()
                .getAll().collect { databaseList ->
                    databaseList.map { entity ->
                        Campground(
                            name = entity.name,
                            description = entity.description,
                            latLong = entity.latLong,
                            images = listOf(CampgroundImage(entity.imageUrl, null))
                        )
                    }.also { mappedList ->
                        campgrounds.clear()
                        campgrounds.addAll(mappedList)
                        campgroundAdapter.notifyDataSetChanged()
                    }
                }
        }

        // Fetch from API
        fetchCampgrounds()
    }

    private fun fetchCampgrounds() {
        val client = AsyncHttpClient()
        Log.d(TAG, "Fetching campgrounds from: $CAMPGROUNDS_URL")

        client.get(CAMPGROUNDS_URL, object : JsonHttpResponseHandler() {
            override fun onFailure(statusCode: Int, headers: Headers?, response: String?, throwable: Throwable?) {
                Log.e(TAG, "Request failed with status code $statusCode", throwable)
            }

            override fun onSuccess(statusCode: Int, headers: Headers, json: JSON) {
                try {
                    val jsonResponse = json.jsonObject.toString()
                    Log.d(TAG, "Raw JSON response: $jsonResponse")

                    val parsedResponse = createJson().decodeFromString<CampgroundResponse>(jsonResponse)

                    parsedResponse.data?.let { list ->
                        lifecycleScope.launch(IO) {
                            val db = (requireActivity().application as CampgroundApplication).db.campgroundDao()
                            db.deleteAll()
                            db.insertAll(
                                list.map {
                                    CampgroundEntity(
                                        name = it.name ?: "",
                                        description = it.description ?: "",
                                        latLong = it.latLong ?: "",
                                        imageUrl = it.images?.firstOrNull()?.url ?: ""
                                    )
                                }
                            )
                        }
                    }
                } catch (e: JSONException) {
                    Log.e(TAG, "JSON Parsing error", e)
                } catch (e: Exception) {
                    Log.e(TAG, "Unexpected error parsing response", e)
                }
            }
        })
    }

    private fun createJson() = Json {
        ignoreUnknownKeys = true
        isLenient = true
        prettyPrint = false
    }
}
