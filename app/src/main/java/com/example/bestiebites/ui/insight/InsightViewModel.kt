package com.example.bestiebites.ui.insight

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import org.json.JSONArray
import java.io.IOException

class InsightViewModel : ViewModel() {

    private val _text = MutableLiveData<String>().apply {
        value = "Macro Trends"
    }
    val text: LiveData<String> = _text

    private val _macroData = MutableLiveData<List<MacroEntry>>()
    val macroData: LiveData<List<MacroEntry>> = _macroData

    init {
        fetchHistory()
    }

    private fun fetchHistory() {
        val request = Request.Builder()
            .url("http://35.209.224.132:4000/history")
            .build()

        val client = OkHttpClient()
        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                Log.e("Insight", "Failed to fetch history", e)
            }

            override fun onResponse(call: Call, response: Response) {
                val body = response.body?.string() ?: return
                val entries = mutableListOf<MacroEntry>()
                try {
                    val array = JSONArray(body)
                    for (i in 0 until array.length()) {
                        val obj = array.getJSONObject(i)
                        val protein = obj.optInt("protein")
                        val fat = obj.optInt("fat")
                        val carbs = obj.optInt("carbs")
                        val label = obj.optString("mealIdentifiedAs", "Meal ${'$'}{i + 1}")
                        entries.add(
                            MacroEntry(
                                label,
                                protein.toFloat(),
                                carbs.toFloat(),
                                fat.toFloat()
                            )
                        )
                    }
                } catch (e: Exception) {
                    Log.e("Insight", "Parsing error", e)
                }

                _macroData.postValue(entries)
            }
        })
    }
}