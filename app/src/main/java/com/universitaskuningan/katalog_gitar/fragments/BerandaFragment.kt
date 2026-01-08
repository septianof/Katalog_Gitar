package com.universitaskuningan.katalog_gitar.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.universitaskuningan.katalog_gitar.R
import com.universitaskuningan.katalog_gitar.adapter.HomeGuitarAdapter
import com.universitaskuningan.katalog_gitar.data.AppDatabase
import com.universitaskuningan.katalog_gitar.data.CategoryEntity
import com.universitaskuningan.katalog_gitar.data.GuitarEntity
import kotlinx.coroutines.launch

class BerandaFragment : Fragment() {

    private lateinit var tvTotalGitar: TextView
    private lateinit var tvTotalMerk: TextView
    private lateinit var btnLihatKatalog: Button
    private lateinit var rvRecentGuitars: RecyclerView
    private lateinit var homeGuitarAdapter: HomeGuitarAdapter
    private var recentGuitars: List<GuitarEntity> = listOf()
    private var categories: List<CategoryEntity> = listOf()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_beranda, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tvTotalGitar = view.findViewById(R.id.tvTotalGitar)
        tvTotalMerk = view.findViewById(R.id.tvTotalMerk)
        btnLihatKatalog = view.findViewById(R.id.btnLihatKatalog)
        rvRecentGuitars = view.findViewById(R.id.rvRecentGuitars)

        setupRecyclerView()
        setupListeners()
        loadData()
    }

    private fun setupRecyclerView() {
        homeGuitarAdapter = HomeGuitarAdapter(recentGuitars, categories) { guitar ->
            // Navigate to Detail
            val fragment = DetailGuitarFragment.newInstance(guitar.id)
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .addToBackStack(null)
                .commit()
        }
        rvRecentGuitars.layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
        rvRecentGuitars.adapter = homeGuitarAdapter
    }

    private fun setupListeners() {
        btnLihatKatalog.setOnClickListener {
            // Switch using BottomNavigation to keep nav visible
            val bottomNav = requireActivity().findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottom_navigation)
            bottomNav.selectedItemId = R.id.nav_katalog
        }
    }

    private fun loadData() {
        lifecycleScope.launch {
            val db = AppDatabase.getDatabase(requireContext())

            // Get Counts
            val guitarCount = db.guitarDao().getGuitarCount()
            val categoryCount = db.categoryDao().getCategoryCount()

            tvTotalGitar.text = guitarCount.toString()
            tvTotalMerk.text = categoryCount.toString()

            // Get Recent Guitars (Limit 4)
            recentGuitars = db.guitarDao().getRecentGuitars(4)
            categories = db.categoryDao().getAllCategories()

            homeGuitarAdapter = HomeGuitarAdapter(recentGuitars, categories) { guitar ->
                val fragment = DetailGuitarFragment.newInstance(guitar.id)
                parentFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .addToBackStack(null)
                    .commit()
            }
            rvRecentGuitars.adapter = homeGuitarAdapter
        }
    }
}
