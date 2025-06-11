package com.example.bestiebites.ui.history

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.util.Log
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.fragment.app.Fragment
import com.example.bestiebites.databinding.FragmentHistoryBinding
import com.example.bestiebites.ui.history.HistoryAdapter
import com.example.bestiebites.ui.history.HistoryItem
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import org.json.JSONArray
import java.io.IOException

class HistoryFragment : Fragment() {

    private var _binding: FragmentHistoryBinding? = null

    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHistoryBinding.inflate(inflater, container, false)
        val root: View = binding.root

        val recyclerView: RecyclerView = binding.recyclerHistory
        adapter = HistoryAdapter(emptyList())
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        fetchHistory()

        return root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun fetchHistory() {
        val request = Request.Builder()
            .url("http://35.209.224.132:4000/history")
            .build()

        val client = OkHttpClient()
        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                Log.e("History", "Failed to fetch history", e)
            }

            override fun onResponse(call: Call, response: Response) {
                val body = response.body?.string() ?: return
                val items = mutableListOf<HistoryItem>()
                try {
                    val array = JSONArray(body)
                    for (i in 0 until array.length()) {
                        val obj = array.getJSONObject(i)
                        val protein = obj.optInt("protein")
                        val fat = obj.optInt("fat")
                        val carbs = obj.optInt("carbs")
                        val meal = obj.optString("mealIdentifiedAs")
                        items.add(HistoryItem(protein, fat, carbs, meal))
                    }
                } catch (e: Exception) {
                    Log.e("History", "Parsing error", e)
                }

                requireActivity().runOnUiThread {
                    adapter.updateData(items)
                }
            }
        })
    }

    private lateinit var adapter: HistoryAdapter
}