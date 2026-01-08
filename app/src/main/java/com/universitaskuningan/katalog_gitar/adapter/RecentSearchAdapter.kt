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
) : RecyclerView.Adapter<RecentSearchAdapter.RecentSearchViewHolder>() {

    inner class RecentSearchViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvSearchQuery: TextView = itemView.findViewById(R.id.tvSearchQuery)
        val ivDelete: ImageView = itemView.findViewById(R.id.ivDelete)

        fun bind(query: String) {
            tvSearchQuery.text = query

            itemView.setOnClickListener {
                onSearchClicked(query)
            }

            ivDelete.setOnClickListener {
                onDeleteClicked(query)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecentSearchViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_recent_search, parent, false)
        return RecentSearchViewHolder(view)
    }

    override fun onBindViewHolder(holder: RecentSearchViewHolder, position: Int) {
        holder.bind(searches[position])
    }

    override fun getItemCount(): Int = searches.size

    fun updateData(newSearches: List<String>) {
        searches = newSearches
        notifyDataSetChanged()
    }
}

