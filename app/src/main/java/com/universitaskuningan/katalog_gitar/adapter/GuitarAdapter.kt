package com.universitaskuningan.katalog_gitar.adapter

import android.graphics.BitmapFactory
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.universitaskuningan.katalog_gitar.R
import com.universitaskuningan.katalog_gitar.data.GuitarEntity
import java.io.File
import java.text.NumberFormat
import java.util.Locale

class GuitarAdapter(
    private var guitars: List<GuitarEntity>,
    private val onItemClick: (GuitarEntity) -> Unit
) : RecyclerView.Adapter<GuitarAdapter.GuitarViewHolder>() {

    inner class GuitarViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivGuitar: ImageView = itemView.findViewById(R.id.ivGuitar)
        val tvGuitarName: TextView = itemView.findViewById(R.id.tvGuitarName)
        val tvGuitarPrice: TextView = itemView.findViewById(R.id.tvGuitarPrice)

        fun bind(guitar: GuitarEntity) {
            tvGuitarName.text = guitar.name

            // Format price to Rupiah
            val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
            tvGuitarPrice.text = formatter.format(guitar.price)

            // Load image from internal storage path
            try {
                val imgFile = File(guitar.image)
                if (imgFile.exists()) {
                    val bitmap = BitmapFactory.decodeFile(imgFile.absolutePath)
                    ivGuitar.setImageBitmap(bitmap)
                } else {
                    // Fallback to placeholder if file not found
                    ivGuitar.setImageResource(R.drawable.ic_logo)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                // Fallback to placeholder on error
                ivGuitar.setImageResource(R.drawable.ic_logo)
            }

            // Set click listener
            itemView.setOnClickListener {
                onItemClick(guitar)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GuitarViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_guitar_grid, parent, false)
        return GuitarViewHolder(view)
    }

    override fun onBindViewHolder(holder: GuitarViewHolder, position: Int) {
        holder.bind(guitars[position])
    }

    override fun getItemCount(): Int = guitars.size

    fun updateData(newGuitars: List<GuitarEntity>) {
        guitars = newGuitars
        notifyDataSetChanged()
    }
}

