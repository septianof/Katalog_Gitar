package com.universitaskuningan.katalog_gitar.fragments

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.universitaskuningan.katalog_gitar.R
import com.universitaskuningan.katalog_gitar.SessionManager
import com.universitaskuningan.katalog_gitar.data.AppDatabase
import com.universitaskuningan.katalog_gitar.data.UserRepository
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class EditProfilFragment : Fragment() {

    private lateinit var etName: EditText
    private lateinit var etUsername: EditText
    private lateinit var etRole: EditText
    private lateinit var ivAvatar: ImageView
    private lateinit var btnSave: Button
    private lateinit var btnBack: ImageView
    private lateinit var tvChangePhoto: TextView

    private lateinit var session: SessionManager
    private lateinit var repository: UserRepository
    private var selectedImageUri: Uri? = null
    private var currentAvatarPath: String? = null

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                selectedImageUri = uri
                ivAvatar.setImageURI(uri)
            }
        }
    }

    private val takePhotoLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val bitmap = result.data?.extras?.getParcelable<Bitmap>("data")
            bitmap?.let {
                val tempUri = saveBitmapToTempFile(it)
                selectedImageUri = tempUri
                ivAvatar.setImageURI(tempUri)
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_edit_profil, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        session = SessionManager(requireContext())
        val database = AppDatabase.getDatabase(requireContext())
        repository = UserRepository(database.userDao())

        initViews(view)
        setupListeners()
        loadUserData()
    }

    private fun initViews(view: View) {
        etName = view.findViewById(R.id.etName)
        etUsername = view.findViewById(R.id.etUsername)
        etRole = view.findViewById(R.id.etRole)
        ivAvatar = view.findViewById(R.id.ivPorfilAvatar)
        btnSave = view.findViewById(R.id.btnSave)
        btnBack = view.findViewById(R.id.btnBack)
        tvChangePhoto = view.findViewById(R.id.tvChangePhoto)
    }

    private fun setupListeners() {
        btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        tvChangePhoto.setOnClickListener {
            showImagePickerBottomSheet()
        }

        ivAvatar.setOnClickListener {
            showImagePickerBottomSheet()
        }

        btnSave.setOnClickListener {
            saveChanges()
        }
    }

    private fun loadUserData() {
        lifecycleScope.launch {
            val userId = session.getUserId()
            val user = repository.getUserById(userId)

            if (user != null) {
                etName.setText(user.name)
                etUsername.setText(user.username)
                etRole.setText(user.role)
                currentAvatarPath = user.avatar

                if (!currentAvatarPath.isNullOrEmpty()) {
                    val file = File(currentAvatarPath)
                    if (file.exists()) {
                        val bitmap = BitmapFactory.decodeFile(file.absolutePath)
                        ivAvatar.setImageBitmap(bitmap)
                    }
                }
            }
        }
    }

    private fun showImagePickerBottomSheet() {
        val dialog = BottomSheetDialog(requireContext())
        val sheetView = layoutInflater.inflate(R.layout.bottom_sheet_pick_image, null)
        dialog.setContentView(sheetView)

        sheetView.findViewById<View>(R.id.btnCamera).setOnClickListener {
            val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            takePhotoLauncher.launch(intent)
            dialog.dismiss()
        }

        sheetView.findViewById<View>(R.id.btnGallery).setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
            pickImageLauncher.launch(intent)
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun saveChanges() {
        val name = etName.text.toString().trim()
        if (name.isEmpty()) {
            Toast.makeText(context, "Nama tidak boleh kosong!", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            val userId = session.getUserId()
            val existingUser = repository.getUserById(userId)

            if (existingUser != null) {
                var avatarPath = currentAvatarPath

                // If new image selected, save it to internal storage
                if (selectedImageUri != null) {
                    avatarPath = saveImageToInternalStorage(selectedImageUri!!)
                }

                val updatedUser = existingUser.copy(
                    name = name,
                    avatar = avatarPath
                )

                repository.updateUser(updatedUser)

                // Update Session
                session.saveSession(
                    userId = updatedUser.id,
                    username = updatedUser.username,
                    name = updatedUser.name,
                    role = updatedUser.role,
                    avatar = updatedUser.avatar
                )

                Toast.makeText(context, "Profil berhasil diperbarui", Toast.LENGTH_SHORT).show()
                parentFragmentManager.popBackStack()
            }
        }
    }

    private fun saveImageToInternalStorage(uri: Uri): String {
        return try {
            val bitmap = if (uri.scheme == "file") {
                BitmapFactory.decodeFile(uri.path)
            } else {
                val inputStream = requireContext().contentResolver.openInputStream(uri)
                BitmapFactory.decodeStream(inputStream)
            }

            val filename = "IMG_${UUID.randomUUID()}.jpg"
            val file = File(requireContext().filesDir, filename)
            val outputStream = FileOutputStream(file)
            bitmap.compress(Bitmap.CompressFormat.JPEG, 80, outputStream)
            outputStream.flush()
            outputStream.close()
            file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
             ""
        }
    }

    // Helper for Camera result (Bitmap to Uri)
    private fun saveBitmapToTempFile(bitmap: Bitmap): Uri {
        val file = File(requireContext().cacheDir, "temp_image.jpg")
        file.createNewFile()
        val bos = java.io.ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, bos)
        val bitmapdata = bos.toByteArray()

        val fos = FileOutputStream(file)
        fos.write(bitmapdata)
        fos.flush()
        fos.close()
        return Uri.fromFile(file)
    }
}

