package com.universitaskuningan.katalog_gitar

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import android.widget.EditText
import android.widget.TextView
import android.widget.Button
import android.view.View
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.universitaskuningan.katalog_gitar.data.UserRepository
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)

        // Inisialisasi SessionManager
        sessionManager = SessionManager(this)

        // Cek apakah user sudah login
        if (sessionManager.isLoggedIn()) {
            // Jika sudah login, langsung ke MainActivity
            navigateToMain()
            return
        }

        enableEdgeToEdge()
        setContentView(R.layout.activity_login)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Inisialisasi View
        val etUsername = findViewById<EditText>(R.id.etUsername)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val tvErrorUsername = findViewById<TextView>(R.id.tvErrorUsername)
        val tvErrorPassword = findViewById<TextView>(R.id.tvErrorPassword)

        // Logic Tombol Login
        btnLogin.setOnClickListener {
            val username = etUsername.text.toString().trim()
            val password = etPassword.text.toString().trim()
            var isValid = true

            // Validasi Username
            if (username.isEmpty()) {
                etUsername.setBackgroundResource(R.drawable.bg_input_error)
                tvErrorUsername.visibility = View.VISIBLE
                isValid = false
            } else {
                etUsername.setBackgroundResource(R.drawable.bg_input_normal)
                tvErrorUsername.visibility = View.GONE
            }

            // Validasi Password
            if (password.isEmpty()) {
                etPassword.setBackgroundResource(R.drawable.bg_input_error)
                tvErrorPassword.visibility = View.VISIBLE
                isValid = false
            } else {
                etPassword.setBackgroundResource(R.drawable.bg_input_normal)
                tvErrorPassword.visibility = View.GONE
            }

            if (isValid) {
                // Logic Login Room
                val database = com.universitaskuningan.katalog_gitar.data.AppDatabase.getDatabase(this@LoginActivity)
                val repository = UserRepository(database.userDao())
                lifecycleScope.launch {
                    val user = repository.login(username, password)
                    if (user == null) {
                        Toast.makeText(
                            this@LoginActivity,
                            "Username atau password salah!",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        // Simpan session
                        sessionManager.saveSession(
                            userId = user.id,
                            username = user.username,
                            name = user.name,
                            role = user.role,
                            avatar = user.avatar
                        )

                        Toast.makeText(
                            this@LoginActivity,
                            "Login berhasil sebagai ${user.role}!",
                            Toast.LENGTH_SHORT
                        ).show()

                        // Navigasi ke MainActivity (Beranda)
                        navigateToMain()
                    }
                }
            }
        }
    }

    private fun navigateToMain() {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish() // Tutup LoginActivity agar tidak bisa kembali ke login dengan tombol back
    }
}