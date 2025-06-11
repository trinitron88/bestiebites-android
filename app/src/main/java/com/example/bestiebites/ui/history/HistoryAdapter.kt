package com.example.bestiebites.ui.history

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.bestiebites.R

class HistoryAdapter(private val items: MutableList<HistoryItem>) : RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder>() {

    class HistoryViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val mealNameText: TextView = view.findViewById(R.id.text_meal_name)
        val macrosText: TextView = view.findViewById(R.id.text_macros)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_history, parent, false)
        return HistoryViewHolder(view)
    }

    override fun onBindViewHolder(holder: HistoryViewHolder, position: Int) {
        val item = items[position]
        holder.mealNameText.text = item.MealIdentifiedAs
        holder.macrosText.text =
            "Meal: ${item.MealIdentifiedAs}, Protein: ${item.protein}g, Carbs: ${item.carbs}g, Fat: ${item.fat}g"
    }

    override fun getItemCount(): Int = items.size

    fun updateData(newItems: List<HistoryItem>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    fun getItem(position: Int): HistoryItem = items[position]

    fun removeItem(position: Int) {
        if (position in items.indices) {
            items.removeAt(position)
            notifyItemRemoved(position)
        }
    }
}

