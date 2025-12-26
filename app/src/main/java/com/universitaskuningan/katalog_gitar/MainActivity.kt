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

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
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
                val repository = UserRepository(this)
                lifecycleScope.launch {
                    val user = repository.login(username, password)
                    if (user == null) {
                        Toast.makeText(
                            this@MainActivity,
                            "Username atau password salah!",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        Toast.makeText(
                            this@MainActivity,
                            "Login berhasil sebagai ${user.role}!",
                            Toast.LENGTH_SHORT
                        ).show()
                        // Navigasi ke BerandaActivity
                        val intent = Intent(this@MainActivity, BerandaActivity::class.java)
                        intent.putExtra("USER_NAME", user.name)
                        intent.putExtra("USER_ROLE", user.role)
                        startActivity(intent)
                        finish() // Tutup MainActivity agar tidak bisa kembali ke login dengan tombol back
                    }
                }
            }
        }
    }
}