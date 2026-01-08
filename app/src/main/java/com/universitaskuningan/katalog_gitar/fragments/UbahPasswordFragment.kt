package com.universitaskuningan.katalog_gitar.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.universitaskuningan.katalog_gitar.R
import com.universitaskuningan.katalog_gitar.SessionManager
import com.universitaskuningan.katalog_gitar.data.AppDatabase
import com.universitaskuningan.katalog_gitar.data.UserRepository
import kotlinx.coroutines.launch

class UbahPasswordFragment : Fragment() {

    private lateinit var etOldPassword: EditText
    private lateinit var etNewPassword: EditText
    private lateinit var etConfirmPassword: EditText
    private lateinit var btnSave: Button
    private lateinit var btnBack: ImageView

    private lateinit var session: SessionManager
    private lateinit var repository: UserRepository

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_ubah_password, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        session = SessionManager(requireContext())
        val database = AppDatabase.getDatabase(requireContext())
        repository = UserRepository(database.userDao())

        initViews(view)
        setupListeners()
    }

    private fun initViews(view: View) {
        etOldPassword = view.findViewById(R.id.etOldPassword)
        etNewPassword = view.findViewById(R.id.etNewPassword)
        etConfirmPassword = view.findViewById(R.id.etConfirmPassword)
        btnSave = view.findViewById(R.id.btnSave)
        btnBack = view.findViewById(R.id.btnBack)
    }

    private fun setupListeners() {
        btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        btnSave.setOnClickListener {
            changePassword()
        }
    }

    private fun changePassword() {
        val oldPass = etOldPassword.text.toString().trim()
        val newPass = etNewPassword.text.toString().trim()
        val confirmPass = etConfirmPassword.text.toString().trim()

        if (oldPass.isEmpty() || newPass.isEmpty() || confirmPass.isEmpty()) {
            Toast.makeText(requireContext(), "Semua kolom wajib diisi!", Toast.LENGTH_SHORT).show()
            return
        }

        if (newPass != confirmPass) {
            Toast.makeText(requireContext(), "Password baru dan konfirmasi tidak cocok!", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            val userId = session.getUserId()
            val user = repository.getUserById(userId)

            if (user != null) {
                // Verify old password
                val oldPassHash = AppDatabase.hashPassword(oldPass)
                if (user.password != oldPassHash) {
                     Toast.makeText(requireContext(), "Password lama salah!", Toast.LENGTH_SHORT).show()
                     return@launch
                }

                // Update password
                val newPassHash = AppDatabase.hashPassword(newPass)
                val updatedUser = user.copy(password = newPassHash)
                repository.updateUser(updatedUser)

                Toast.makeText(requireContext(), "Password berhasil diubah", Toast.LENGTH_SHORT).show()
                parentFragmentManager.popBackStack()
            } else {
                 Toast.makeText(requireContext(), "User tidak ditemukan", Toast.LENGTH_SHORT).show()
            }
        }
    }
}

