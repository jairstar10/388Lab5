package com.codepath.campgrounds

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.codepath.asynchttpclient.AsyncHttpClient
import com.codepath.asynchttpclient.callback.JsonHttpResponseHandler
import com.codepath.asynchttpclient.callback.JsonHttpResponseHandler.JSON
import com.codepath.campgrounds.databinding.FragmentParksBinding
import kotlinx.coroutines.launch
import okhttp3.Headers
import org.json.JSONException

private const val TAG = "ParksFragment"
private val PARKS_API_KEY = BuildConfig.API_KEY
private val PARKS_URL = "https://developer.nps.gov/api/v1/parks?api_key=$PARKS_API_KEY"


class ParksFragment : Fragment() {

    private var _binding: FragmentParksBinding? = null
    private val binding get() = _binding!!

    private val parks = mutableListOf<Park>()
    private lateinit var adapter: ParksAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentParksBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Set up RecyclerView
        adapter = ParksAdapter(parks)
        binding.rvParks.adapter = adapter
        binding.rvParks.layoutManager = LinearLayoutManager(requireContext())

        // Fetch park data
        fetchParks()
    }

    private fun fetchParks() {
        val client = AsyncHttpClient()
        Log.d(TAG, "Fetching parks from: $PARKS_URL")

        client.get(PARKS_URL, object : JsonHttpResponseHandler() {

            override fun onSuccess(statusCode: Int, headers: Headers?, json: JSON) {
                try {
                    val dataArray = json.jsonObject.getJSONArray("data")
                    for (i in 0 until dataArray.length()) {
                        val parkObj = dataArray.getJSONObject(i)
                        val name = parkObj.getString("fullName")
                        val description = parkObj.getString("description")
                        val imageUrl = parkObj
                            .getJSONArray("images")
                            .optJSONObject(0)
                            ?.getString("url") ?: ""

                        parks.add(Park(name, description, imageUrl))
                    }

                    lifecycleScope.launch {
                        adapter.notifyDataSetChanged()
                    }

                } catch (e: JSONException) {
                    Log.e(TAG, "JSON Parsing error", e)
                }
            }

            override fun onFailure(
                statusCode: Int,
                headers: Headers?,
                response: String?,
                throwable: Throwable?
            ) {
                Log.e(TAG, "Request failed with status code: $statusCode", throwable)
            }
        })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun newInstance(): ParksFragment = ParksFragment()
    }
}
