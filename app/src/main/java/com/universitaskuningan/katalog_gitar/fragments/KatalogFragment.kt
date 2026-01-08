package com.universitaskuningan.katalog_gitar.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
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
import com.universitaskuningan.katalog_gitar.adapter.RecentSearchAdapter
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

    // Search Layout Components
    private lateinit var layoutSearchOverlay: View
    private lateinit var etSearch: EditText
    private lateinit var tvCancelSearch: TextView
    private lateinit var ivSearch: ImageView
    private lateinit var rvRecentSearches: RecyclerView
    private lateinit var recentSearchAdapter: RecentSearchAdapter
    private val recentSearches = mutableListOf("Fender Stratocaster", "Gibson Lespaul", "Ibanez RG550")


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

        // Bind Search Components
        layoutSearchOverlay = view.findViewById(R.id.layoutSearchOverlay)
        etSearch = view.findViewById(R.id.etSearch)
        tvCancelSearch = view.findViewById(R.id.tvCancelSearch)
        ivSearch = view.findViewById(R.id.ivSearch)
        rvRecentSearches = view.findViewById(R.id.rvRecentSearches)

        setupRecyclerViews()
        setupSearch()
        loadData()

        fabAdd.setOnClickListener {
            Toast.makeText(context, "Fitur Tambah Gitar akan segera hadir!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupSearch() {
        // Open Search Overlay
        ivSearch.setOnClickListener {
            layoutSearchOverlay.visibility = View.VISIBLE
            fabAdd.visibility = View.GONE
            etSearch.requestFocus()
            // Optionally show keyboard here
        }

        // Close Search Overlay (Cancel)
        tvCancelSearch.setOnClickListener {
            hideSearchOverlay()
            // Reset filter if desired, or keep current state.
            // For now let's just close overlay.
             etSearch.text.clear()
             filterGuitars(CategoryEntity(0, "Semua")) // Reset to all
        }

        // Handle Search Input (IME Action)
        etSearch.setOnEditorActionListener { v, actionId, event ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                performSearch(v.text.toString())
                true
            } else {
                false
            }
        }

        // Setup Recent Searches
        rvRecentSearches.layoutManager = LinearLayoutManager(context)
        recentSearchAdapter = RecentSearchAdapter(
            recentSearches,
            onSearchClicked = { query ->
                etSearch.setText(query)
                performSearch(query)
            },
            onDeleteClicked = { query ->
                recentSearches.remove(query)
                recentSearchAdapter.updateData(recentSearches)
            }
        )
        rvRecentSearches.adapter = recentSearchAdapter
    }

    private fun hideSearchOverlay() {
        layoutSearchOverlay.visibility = View.GONE
        fabAdd.visibility = View.VISIBLE
        // Hide keyboard here if needed
    }

    private fun performSearch(query: String) {
        if (query.isEmpty()) {
            guitarAdapter.updateData(allGuitars)
        } else {
            val filteredList = allGuitars.filter {
                it.name.contains(query, ignoreCase = true)
            }
            guitarAdapter.updateData(filteredList)

            // Add to recent if not exists
            if (!recentSearches.contains(query)) {
                recentSearches.add(0, query)
                recentSearchAdapter.updateData(recentSearches)
            }
        }
        hideSearchOverlay()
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
