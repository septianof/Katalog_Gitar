package com.universitaskuningan.katalog_gitar.fragments

import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.universitaskuningan.katalog_gitar.LoginActivity
import com.universitaskuningan.katalog_gitar.R
import com.universitaskuningan.katalog_gitar.SessionManager
import java.io.File

class ProfilFragment : Fragment() {

    private lateinit var session: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_profil, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        session = SessionManager(requireContext())

        // Views
        val tvName = view.findViewById<TextView>(R.id.tvProfileName)
        val tvRole = view.findViewById<TextView>(R.id.tvProfileRole)
        val ivAvatar = view.findViewById<ImageView>(R.id.ivPorfilAvatar)
        val btnLogout = view.findViewById<View>(R.id.btnLogout)
        val btnEditProfile = view.findViewById<View>(R.id.btnEditProfile)
        val btnChangePassword = view.findViewById<View>(R.id.btnChangePassword)

        // Set Data
        tvName.text = session.getName() ?: "Pengguna"
        tvRole.text = session.getRole() ?: "User"

        // Load Avatar
        val avatarPath = session.getAvatar()
        if (!avatarPath.isNullOrEmpty()) {
            val file = File(avatarPath)
            if (file.exists()) {
                val bitmap = BitmapFactory.decodeFile(file.absolutePath)
                ivAvatar.setImageBitmap(bitmap)
            } else {
                ivAvatar.setImageResource(R.drawable.ic_profile)
            }
        } else {
            ivAvatar.setImageResource(R.drawable.ic_profile)
        }

        // Edit Profile Navigation
        btnEditProfile.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, EditProfilFragment())
                .addToBackStack(null)
                .commit()
        }

        // Change Password Navigation
        btnChangePassword.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, UbahPasswordFragment())
                .addToBackStack(null)
                .commit()
        }

        // Logout
        btnLogout.setOnClickListener {
            session.clearSession()
            val intent = Intent(requireContext(), LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            requireActivity().finish()
        }
    }
}
