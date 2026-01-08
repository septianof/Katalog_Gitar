package com.universitaskuningan.katalog_gitar.fragments

import android.app.AlertDialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.universitaskuningan.katalog_gitar.R
import com.universitaskuningan.katalog_gitar.adapter.CategoryListAdapter
import com.universitaskuningan.katalog_gitar.data.AppDatabase
import com.universitaskuningan.katalog_gitar.data.CategoryEntity
import com.universitaskuningan.katalog_gitar.data.CategoryRepository
import kotlinx.coroutines.launch

class KategoriFragment : Fragment() {

    private lateinit var rvCategories: RecyclerView
    private lateinit var fabAddCategory: FloatingActionButton
    private lateinit var adapter: CategoryListAdapter
    private lateinit var repository: CategoryRepository

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_kategori, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Init DB & Repository
        val database = AppDatabase.getDatabase(requireContext())
        repository = CategoryRepository(database.categoryDao())

        // Init Views
        rvCategories = view.findViewById(R.id.rvCategories)
        fabAddCategory = view.findViewById(R.id.fabAddCategory)

        setupRecyclerView()
        setupListeners()
        loadData()
    }

    private fun setupRecyclerView() {
        adapter = CategoryListAdapter(
            categories = listOf(),
            onEditClick = { category ->
                showCategoryDialog(category)
            },
            onDeleteClick = { category ->
                showDeleteDialog(category)
            }
        )
        rvCategories.layoutManager = LinearLayoutManager(context)
        rvCategories.adapter = adapter
    }

    private fun setupListeners() {
        fabAddCategory.setOnClickListener {
            showCategoryDialog(null)
        }
    }

    private fun loadData() {
        lifecycleScope.launch {
            val categories = repository.getAllCategories()
            adapter.updateData(categories)
        }
    }

    private fun showCategoryDialog(category: CategoryEntity?) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_category_input, null)
        val builder = AlertDialog.Builder(requireContext())
            .setView(dialogView)

        val dialog = builder.create()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val tvTitle = dialogView.findViewById<TextView>(R.id.tvDialogTitle)
        val etName = dialogView.findViewById<EditText>(R.id.etCategoryName)
        val btnCancel = dialogView.findViewById<Button>(R.id.btnCancel)
        val btnSave = dialogView.findViewById<Button>(R.id.btnSave)

        if (category != null) {
            tvTitle.text = "Ubah Kategori"
            etName.setText(category.name)
        } else {
            tvTitle.text = "Tambah Kategori"
            etName.text.clear()
        }

        btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        btnSave.setOnClickListener {
            val name = etName.text.toString().trim()
            if (name.isNotEmpty()) {
                saveCategory(name, category?.id)
                dialog.dismiss()
            } else {
                Toast.makeText(requireContext(), "Nama kategori tidak boleh kosong", Toast.LENGTH_SHORT).show()
            }
        }

        dialog.show()
    }

    private fun showDeleteDialog(category: CategoryEntity) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_delete_category, null)
        val builder = AlertDialog.Builder(requireContext())
            .setView(dialogView)

        val dialog = builder.create()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val btnCancel = dialogView.findViewById<Button>(R.id.btnCancel)
        val btnConfirm = dialogView.findViewById<Button>(R.id.btnConfirmDelete)

        btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        btnConfirm.setOnClickListener {
            deleteCategory(category)
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun saveCategory(name: String, id: Int?) {
        lifecycleScope.launch {
            if (id == null) {
                // Insert
                val newCategory = CategoryEntity(name = name)
                repository.insertCategory(newCategory)
                Toast.makeText(requireContext(), "Kategori berhasil ditambahkan", Toast.LENGTH_SHORT).show()
            } else {
                // Update
                val updateCategory = CategoryEntity(id = id, name = name)
                repository.updateCategory(updateCategory)
                Toast.makeText(requireContext(), "Kategori berhasil diubah", Toast.LENGTH_SHORT).show()
            }
            loadData()
        }
    }

    private fun deleteCategory(category: CategoryEntity) {
        lifecycleScope.launch {
            try {
                repository.deleteCategory(category)
                Toast.makeText(requireContext(), "Kategori berhasil dihapus", Toast.LENGTH_SHORT).show()
                loadData()
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Gagal menghapus kategori: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
