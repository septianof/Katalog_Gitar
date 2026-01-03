package com.universitaskuningan.katalog_gitar.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.universitaskuningan.katalog_gitar.R
import com.universitaskuningan.katalog_gitar.adapter.CategoryAdapter
import com.universitaskuningan.katalog_gitar.adapter.GuitarAdapter
import com.universitaskuningan.katalog_gitar.data.AppDatabase
import com.universitaskuningan.katalog_gitar.data.CategoryEntity
import com.universitaskuningan.katalog_gitar.data.GuitarEntity
import kotlinx.coroutines.launch

class KatalogFragment : Fragment() {

    private lateinit var rvCategories: RecyclerView
    private lateinit var rvGuitars: RecyclerView
    private lateinit var fabAdd: FloatingActionButton
    private lateinit var categoryAdapter: CategoryAdapter
    private lateinit var guitarAdapter: GuitarAdapter
    private var allGuitars: List<GuitarEntity> = listOf()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_katalog, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        rvCategories = view.findViewById(R.id.rvCategories)
        rvGuitars = view.findViewById(R.id.rvGuitars)
        fabAdd = view.findViewById(R.id.fabAdd)

        setupRecyclerViews()
        loadData()

        fabAdd.setOnClickListener {
            Toast.makeText(context, "Fitur Tambah Gitar akan segera hadir!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupRecyclerViews() {
        // Setup Guitar RecyclerView
        rvGuitars.layoutManager = GridLayoutManager(context, 2)
        guitarAdapter = GuitarAdapter(listOf()) { guitar ->
            // Navigate to DetailGuitarFragment
            val detailFragment = DetailGuitarFragment.newInstance(guitar.id)
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, detailFragment)
                .addToBackStack(null)
                .commit()
        }
        rvGuitars.adapter = guitarAdapter

        // Setup Category RecyclerView
        rvCategories.layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
    }

    private fun loadData() {
        val database = AppDatabase.getDatabase(requireContext())
        val categoryDao = database.categoryDao()
        val guitarDao = database.guitarDao()

        lifecycleScope.launch {
            // Load Categories
            val categories = categoryDao.getAllCategories().toMutableList()
            // Add "Semua" category at the beginning
            categories.add(0, CategoryEntity(id = 0, name = "Semua"))

            categoryAdapter = CategoryAdapter(categories) { selectedCategory ->
                filterGuitars(selectedCategory)
            }
            rvCategories.adapter = categoryAdapter

            // Load Guitars
            allGuitars = guitarDao.getAllGuitars()
            guitarAdapter.updateData(allGuitars)
        }
    }

    private fun filterGuitars(category: CategoryEntity) {
        if (category.id == 0) { // "Semua"
            guitarAdapter.updateData(allGuitars)
        } else {
            val filteredList = allGuitars.filter { it.categoryId == category.id }
            guitarAdapter.updateData(filteredList)
        }
    }
}
