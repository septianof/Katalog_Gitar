package com.universitaskuningan.katalog_gitar.adapter

import android.graphics.BitmapFactory
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.universitaskuningan.katalog_gitar.R
import com.universitaskuningan.katalog_gitar.data.CategoryEntity
import com.universitaskuningan.katalog_gitar.data.GuitarEntity
import java.io.File

class HomeGuitarAdapter(
    private var guitars: List<GuitarEntity>,
    private val categories: List<CategoryEntity>,
    private val onItemClick: (GuitarEntity) -> Unit
) : RecyclerView.Adapter<HomeGuitarAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivGuitarImage: ImageView = view.findViewById(R.id.ivGuitarImage)
        val tvGuitarName: TextView = view.findViewById(R.id.tvGuitarName)
        val tvCategory: TextView = view.findViewById(R.id.tvCategory)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_guitar_horizontal, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val guitar = guitars[position]

        holder.tvGuitarName.text = guitar.name

        // Find category name
        val categoryName = categories.find { it.id == guitar.categoryId }?.name ?: "Unknown"
        holder.tvCategory.text = categoryName

        // Load image
        loadImage(holder.ivGuitarImage, guitar.image)

        holder.itemView.setOnClickListener {
            onItemClick(guitar)
        }
    }

    override fun getItemCount() = guitars.size

    fun updateData(newGuitars: List<GuitarEntity>) {
        guitars = newGuitars
        notifyDataSetChanged()
    }

    private fun loadImage(imageView: ImageView, imagePath: String) {
        try {
            // Try loading from internal storage first (absolute path)
            val file = File(imagePath)
            if (file.exists()) {
                val bitmap = BitmapFactory.decodeFile(file.absolutePath)
                imageView.setImageBitmap(bitmap)
            } else {
                // Try with context.filesDir as fallback
                val fileFromContext = File(imageView.context.filesDir, imagePath)
                if (fileFromContext.exists()) {
                    val bitmap = BitmapFactory.decodeFile(fileFromContext.absolutePath)
                    imageView.setImageBitmap(bitmap)
                } else {
                    imageView.setImageResource(R.drawable.ic_logo)
                }
            }
        } catch (e: Exception) {
            imageView.setImageResource(R.drawable.ic_logo)
        }
    }
}

