package com.universitaskuningan.katalog_gitar.fragments

import android.graphics.BitmapFactory
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.universitaskuningan.katalog_gitar.MainActivity
import com.universitaskuningan.katalog_gitar.R
import com.universitaskuningan.katalog_gitar.data.AppDatabase
import kotlinx.coroutines.launch
import java.io.File
import java.text.NumberFormat
import java.util.Locale

class DetailGuitarFragment : Fragment() {
    private var guitarId: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            guitarId = it.getInt(ARG_GUITAR_ID, 0)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_detail_guitar, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val btnBack = view.findViewById<ImageView>(R.id.btnBack)
        val btnEdit = view.findViewById<ImageView>(R.id.btnEdit)
        val btnDelete = view.findViewById<ImageView>(R.id.btnDelete)
        val imgGuitar = view.findViewById<ImageView>(R.id.imgGuitar)
        val txtGuitarName = view.findViewById<TextView>(R.id.txtGuitarName)
        val txtGuitarPrice = view.findViewById<TextView>(R.id.txtGuitarPrice)
        val txtDescription = view.findViewById<TextView>(R.id.txtDescription)
        val layoutSpecification = view.findViewById<LinearLayout>(R.id.layoutSpecification)

        // Back button
        btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        // Load guitar data
        loadGuitarDetail(imgGuitar, txtGuitarName, txtGuitarPrice, txtDescription, layoutSpecification)

        // Edit button
        btnEdit.setOnClickListener {
            val fragment = TambahGitarFragment()
            val args = Bundle()
            args.putInt("guitar_id", guitarId)
            fragment.arguments = args

            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .addToBackStack(null)
                .commit()
        }

        // Delete button
        btnDelete.setOnClickListener {
            showDeleteConfirmationDialog()
        }
    }

    private fun showDeleteConfirmationDialog() {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_delete_confirmation, null)
        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .setCancelable(true)
            .create()

        // Set background transparent to show rounded corners
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val btnCancel = dialogView.findViewById<Button>(R.id.btnCancel)
        val btnConfirmDelete = dialogView.findViewById<Button>(R.id.btnConfirmDelete)

        btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        btnConfirmDelete.setOnClickListener {
            deleteGuitar()
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun deleteGuitar() {
        lifecycleScope.launch {
            try {
                val db = AppDatabase.getDatabase(requireContext())
                val guitar = db.guitarDao().getGuitarById(guitarId)
                if (guitar != null) {
                    db.guitarDao().deleteGuitar(guitar)
                    Toast.makeText(requireContext(), "Gitar berhasil dihapus", Toast.LENGTH_SHORT).show()
                    parentFragmentManager.popBackStack()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Gagal menghapus gitar: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Hide bottom navigation when in detail fragment
        (activity as? MainActivity)?.hideBottomNav()
    }

    private fun loadGuitarDetail(
        imgGuitar: ImageView,
        txtGuitarName: TextView,
        txtGuitarPrice: TextView,
        txtDescription: TextView,
        layoutSpecification: LinearLayout
    ) {
        lifecycleScope.launch {
            try {
                val db = AppDatabase.getDatabase(requireContext())
                val guitar = db.guitarDao().getGuitarById(guitarId)

                if (guitar != null) {
                    // Set guitar name
                    txtGuitarName.text = guitar.name

                    // Format and set price
                    val formattedPrice = formatRupiah(guitar.price)
                    txtGuitarPrice.text = formattedPrice

                    // Set description
                    txtDescription.text = guitar.description

                    // Parse and display specification
                    displaySpecification(guitar.specification, layoutSpecification)

                    // Load image
                    loadImage(imgGuitar, guitar.image)
                } else {
                    Toast.makeText(requireContext(), "Gitar tidak ditemukan", Toast.LENGTH_SHORT).show()
                    parentFragmentManager.popBackStack()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadImage(imageView: ImageView, imagePath: String) {
        try {
            // Try loading from internal storage with absolute path first
            val file = File(imagePath)
            if (file.exists()) {
                val bitmap = BitmapFactory.decodeFile(file.absolutePath)
                imageView.setImageBitmap(bitmap)
            } else {
                // Try with context.filesDir
                val fileFromContext = File(requireContext().filesDir, imagePath)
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

    private fun displaySpecification(specification: String, container: LinearLayout) {
        container.removeAllViews()

        // Parse specification string (format can be "Key: Value\nKey: Value" or "Key: Value, Key: Value")
        // First try splitting by newline, if only one line then split by comma
        val lines = if (specification.contains("\n")) {
            specification.split("\n")
        } else {
            specification.split(",").map { it.trim() }
        }

        for (line in lines) {
            if (line.contains(":")) {
                val parts = line.split(":", limit = 2)
                if (parts.size == 2) {
                    val key = parts[0].trim()
                    val value = parts[1].trim()

                    // Create horizontal layout for each spec item
                    val itemLayout = LinearLayout(requireContext()).apply {
                        orientation = LinearLayout.HORIZONTAL
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply {
                            bottomMargin = 12
                        }
                    }

                    // Key TextView (left)
                    val keyTextView = TextView(requireContext()).apply {
                        text = "$key:"
                        textSize = 14f
                        setTextColor(ContextCompat.getColor(requireContext(), R.color.text_primary))
                        layoutParams = LinearLayout.LayoutParams(
                            0,
                            LinearLayout.LayoutParams.WRAP_CONTENT,
                            1f
                        )
                    }

                    // Value TextView (right)
                    val valueTextView = TextView(requireContext()).apply {
                        text = value
                        textSize = 14f
                        setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary))
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.WRAP_CONTENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        )
                    }

                    itemLayout.addView(keyTextView)
                    itemLayout.addView(valueTextView)
                    container.addView(itemLayout)
                }
            }
        }
    }

    private fun formatRupiah(price: Double): String {
        val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        return formatter.format(price).replace("Rp", "Rp ")
    }

    companion object {
        private const val ARG_GUITAR_ID = "guitar_id"

        fun newInstance(guitarId: Int) = DetailGuitarFragment().apply {
            arguments = Bundle().apply {
                putInt(ARG_GUITAR_ID, guitarId)
            }
        }
    }
}
