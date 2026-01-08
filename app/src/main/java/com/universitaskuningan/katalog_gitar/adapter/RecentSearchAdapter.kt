package com.universitaskuningan.katalog_gitar.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.universitaskuningan.katalog_gitar.R

class RecentSearchAdapter(
    private var searches: List<String>,
    private val onSearchClicked: (String) -> Unit,
    private val onDeleteClicked: (String) -> Unit
) : RecyclerView.Adapter<RecentSearchAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvSearchQuery: TextView = view.findViewById(R.id.tvSearchQuery)
        val ivDelete: ImageView = view.findViewById(R.id.ivDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_recent_search, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val query = searches[position]
        holder.tvSearchQuery.text = query

        holder.itemView.setOnClickListener {
            onSearchClicked(query)
        }

        holder.ivDelete.setOnClickListener {
            onDeleteClicked(query)
        }
    }

    override fun getItemCount() = searches.size

    fun updateData(newSearches: List<String>) {
        searches = newSearches
        notifyDataSetChanged()
    }
}
