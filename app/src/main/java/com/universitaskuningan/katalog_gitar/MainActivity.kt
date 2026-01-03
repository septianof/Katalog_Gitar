package com.universitaskuningan.katalog_gitar

import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.universitaskuningan.katalog_gitar.fragments.BerandaFragment
import com.universitaskuningan.katalog_gitar.fragments.KatalogFragment
import com.universitaskuningan.katalog_gitar.fragments.KategoriFragment
import com.universitaskuningan.katalog_gitar.fragments.ProfilFragment

class MainActivity : AppCompatActivity() {
    private lateinit var bottomNav: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.fragment_container)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Set default fragment (Beranda)
        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, BerandaFragment())
                .commit()
        }

        // Setup Bottom Navigation
        bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_beranda -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.fragment_container, BerandaFragment())
                        .commit()
                    true
                }
                R.id.nav_katalog -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.fragment_container, KatalogFragment())
                        .commit()
                    true
                }
                R.id.nav_kategori -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.fragment_container, KategoriFragment())
                        .commit()
                    true
                }
                R.id.nav_profil -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.fragment_container, ProfilFragment())
                        .commit()
                    true
                }
                else -> false
            }
        }

        // Listen for fragment backstack changes
        supportFragmentManager.addOnBackStackChangedListener {
            updateBottomNavVisibility()
        }
    }

    override fun onResume() {
        super.onResume()
        // Update bottom nav visibility after configuration changes (like dark/light mode)
        updateBottomNavVisibility()
    }

    private fun updateBottomNavVisibility() {
        // Hide bottom nav if there's something in the backstack (e.g., DetailGuitarFragment)
        bottomNav.visibility = if (supportFragmentManager.backStackEntryCount > 0) {
            View.GONE
        } else {
            View.VISIBLE
        }
    }

    fun hideBottomNav() {
        bottomNav.visibility = View.GONE
    }

    fun showBottomNav() {
        bottomNav.visibility = View.VISIBLE
    }
}


