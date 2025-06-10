package com.example.bestiebites.ui.insight

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class InsightViewModel : ViewModel() {

    private val _text = MutableLiveData<String>().apply {
        value = "Macro Trends"
    }
    val text: LiveData<String> = _text

    private val _macroData = MutableLiveData<List<MacroEntry>>().apply {
        value = listOf(
            MacroEntry("Mon", 25f, 40f, 15f),
            MacroEntry("Tue", 30f, 42f, 18f),
            MacroEntry("Wed", 28f, 38f, 20f),
            MacroEntry("Thu", 32f, 45f, 17f),
            MacroEntry("Fri", 27f, 40f, 14f)
        )
    }
    val macroData: LiveData<List<MacroEntry>> = _macroData
}