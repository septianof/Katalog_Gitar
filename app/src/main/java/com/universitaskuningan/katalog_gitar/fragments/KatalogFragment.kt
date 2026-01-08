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
    private lateinit var tvEmptyState: TextView
    private lateinit var recentSearchAdapter: RecentSearchAdapter
    private val recentSearches = mutableListOf<String>()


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
        tvEmptyState = view.findViewById(R.id.tvEmptyState)

        setupRecyclerViews()
        setupSearch()
        loadData()
        loadRecentSearches()

        fabAdd.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, TambahGitarFragment())
                .addToBackStack(null)
                .commit()
        }
    }

    private fun setupSearch() {
        // Open Search Overlay
        ivSearch.setOnClickListener {
            layoutSearchOverlay.visibility = View.VISIBLE
            fabAdd.visibility = View.GONE
            etSearch.requestFocus()
            tvEmptyState.visibility = View.GONE
        }

        // Close Search Overlay (Cancel)
        tvCancelSearch.setOnClickListener {
            hideSearchOverlay()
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
                deleteSearchHistory(query)
            }
        )
        rvRecentSearches.adapter = recentSearchAdapter
    }

    private fun loadRecentSearches() {
        val sharedPreferences = requireContext().getSharedPreferences("search_history", android.content.Context.MODE_PRIVATE)

        lifecycleScope.launch {
            // Load dari SharedPreferences
            val savedSearches = sharedPreferences.getString("searches", "") ?: ""
            if (savedSearches.isNotEmpty()) {
                recentSearches.clear()
                recentSearches.addAll(savedSearches.split("|").filter { it.isNotEmpty() }.take(10))
                recentSearchAdapter.updateData(recentSearches)
            }
        }
    }

    private fun saveSearchHistory(query: String) {
        val sharedPreferences = requireContext().getSharedPreferences("search_history", android.content.Context.MODE_PRIVATE)

        // Remove if exists, add to front
        if (recentSearches.contains(query)) {
            recentSearches.remove(query)
        }
        recentSearches.add(0, query)

        // Keep only 10 most recent
        if (recentSearches.size > 10) {
            recentSearches.removeAt(recentSearches.size - 1)
        }

        // Save to SharedPreferences
        val editor = sharedPreferences.edit()
        editor.putString("searches", recentSearches.joinToString("|"))
        editor.apply()

        recentSearchAdapter.updateData(recentSearches)
    }

    private fun deleteSearchHistory(query: String) {
        recentSearches.remove(query)

        val sharedPreferences = requireContext().getSharedPreferences("search_history", android.content.Context.MODE_PRIVATE)
        val editor = sharedPreferences.edit()
        editor.putString("searches", recentSearches.joinToString("|"))
        editor.apply()

        recentSearchAdapter.updateData(recentSearches)
    }

    private fun hideSearchOverlay() {
        layoutSearchOverlay.visibility = View.GONE
        fabAdd.visibility = View.VISIBLE
        tvEmptyState.visibility = View.GONE
    }

    private fun performSearch(query: String) {
        if (query.isEmpty()) {
            guitarAdapter.updateData(allGuitars)
            tvEmptyState.visibility = View.GONE
        } else {
            val filteredList = allGuitars.filter {
                it.name.contains(query, ignoreCase = true)
            }

            if (filteredList.isEmpty()) {
                // Show empty state
                tvEmptyState.visibility = View.VISIBLE
                guitarAdapter.updateData(emptyList())
            } else {
                tvEmptyState.visibility = View.GONE
                guitarAdapter.updateData(filteredList)
            }

            // Save search history
            saveSearchHistory(query)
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
        tvEmptyState.visibility = View.GONE
    }
}

