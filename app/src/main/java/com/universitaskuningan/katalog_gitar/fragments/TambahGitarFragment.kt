package com.universitaskuningan.katalog_gitar.fragments

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.universitaskuningan.katalog_gitar.R
import com.universitaskuningan.katalog_gitar.data.AppDatabase
import com.universitaskuningan.katalog_gitar.data.CategoryEntity
import com.universitaskuningan.katalog_gitar.data.GuitarEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class TambahGitarFragment : Fragment() {

    private lateinit var etGuitarName: EditText
    private lateinit var tvErrorName: TextView
    private lateinit var tvErrorCategory: TextView
    private lateinit var spinnerCategory: Spinner
    private lateinit var etGuitarPrice: EditText
    private lateinit var etDescription: EditText
    private lateinit var layoutSpecificationsContainer: LinearLayout
    private lateinit var ivUploadedImage: ImageView
    private lateinit var layoutUploadPlaceholder: LinearLayout
    private lateinit var btnSelectImage: Button
    private lateinit var btnSave: Button
    private lateinit var btnBack: ImageView
    private lateinit var btnAddSpec: ImageButton

    private var selectedCategoryId: Int = -1
    private var selectedImageUri: Uri? = null
    private var categoriesList: List<CategoryEntity> = listOf()

    // Activity Results
    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                selectedImageUri = uri
                showImage(uri)
            }
        }
    }

    private val takePhotoLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val bitmap = result.data?.extras?.getParcelable<Bitmap>("data")
            bitmap?.let {
                // Save bitmap to temp file to get Uri
                val tempUri = saveBitmapToTempFile(it)
                selectedImageUri = tempUri
                showImage(tempUri)
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_tambah_gitar, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initViews(view)
        setupListeners()
        loadCategories()

        // Add one empty specification row by default
        addSpecificationRow()
    }

    private fun initViews(view: View) {
        etGuitarName = view.findViewById(R.id.etGuitarName)
        tvErrorName = view.findViewById(R.id.tvErrorName)
        tvErrorCategory = view.findViewById(R.id.tvErrorCategory)
        spinnerCategory = view.findViewById(R.id.spinnerCategory)
        etGuitarPrice = view.findViewById(R.id.etGuitarPrice)
        etDescription = view.findViewById(R.id.etDescription)
        layoutSpecificationsContainer = view.findViewById(R.id.layoutSpecificationsContainer)
        ivUploadedImage = view.findViewById(R.id.ivUploadedImage)
        layoutUploadPlaceholder = view.findViewById(R.id.layoutUploadPlaceholder)
        btnSelectImage = view.findViewById(R.id.btnSelectImage)
        btnSave = view.findViewById(R.id.btnSave)
        btnBack = view.findViewById(R.id.btnBack)
        btnAddSpec = view.findViewById(R.id.btnAddSpec)
    }

    private fun setupListeners() {
        btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        btnSelectImage.setOnClickListener {
            showImagePickerBottomSheet()
        }

        // Also ensure clicking the placeholder area triggers picker
        view?.findViewById<View>(R.id.layoutUploadImage)?.setOnClickListener {
            showImagePickerBottomSheet()
        }

        btnAddSpec.setOnClickListener {
            addSpecificationRow()
        }

        btnSave.setOnClickListener {
            if (validateInput()) {
                saveGuitar()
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

        sheetView.findViewById<View>(R.id.btnCancel).setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun showImage(uri: Uri) {
        ivUploadedImage.setImageURI(uri)
        ivUploadedImage.visibility = View.VISIBLE
        layoutUploadPlaceholder.visibility = View.GONE
    }

    private fun loadCategories() {
        lifecycleScope.launch {
            val db = AppDatabase.getDatabase(requireContext())
            categoriesList = db.categoryDao().getAllCategories()

            val categoryNames = mutableListOf("Pilih Kategori")
            categoryNames.addAll(categoriesList.map { it.name })

            val adapter = object : ArrayAdapter<String>(requireContext(), R.layout.item_spinner, categoryNames) {
                override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
                    val view = super.getDropDownView(position, convertView, parent) as TextView
                    if (position == 0) {
                        view.setTextColor(ContextCompat.getColor(context, R.color.text_secondary))
                    } else {
                        view.setTextColor(ContextCompat.getColor(context, R.color.text_primary))
                    }
                    return view
                }

                override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                    val view = super.getView(position, convertView, parent) as TextView
                    if (position == 0) {
                        view.setTextColor(ContextCompat.getColor(context, R.color.text_secondary))
                    } else {
                        view.setTextColor(ContextCompat.getColor(context, R.color.text_primary))
                    }
                    return view
                }
            }
            adapter.setDropDownViewResource(R.layout.item_spinner_dropdown)
            spinnerCategory.adapter = adapter

            spinnerCategory.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                    if (position == 0) {
                        selectedCategoryId = -1
                    } else {
                        selectedCategoryId = categoriesList[position - 1].id
                        tvErrorCategory.visibility = View.GONE
                        spinnerCategory.setBackgroundResource(R.drawable.bg_input_normal)
                    }
                }

                override fun onNothingSelected(parent: AdapterView<*>) {}
            }
        }
    }

    private fun addSpecificationRow() {
        val specView = layoutInflater.inflate(R.layout.item_specification_input, layoutSpecificationsContainer, false)
        val btnDelete = specView.findViewById<ImageButton>(R.id.btnDeleteSpec)

        btnDelete.setOnClickListener {
            if (layoutSpecificationsContainer.childCount > 1) {
                layoutSpecificationsContainer.removeView(specView)
            } else {
                Toast.makeText(context, "Spesifikasi minimal harus ada satu!", Toast.LENGTH_SHORT).show()
            }
        }

        layoutSpecificationsContainer.addView(specView)
    }

    private fun validateInput(): Boolean {
        var isValid = true

        // Validasi Gambar
        if (selectedImageUri == null) {
             Toast.makeText(context, "Gambar wajib dipilih!", Toast.LENGTH_SHORT).show()
             return false
        }

        // Validasi Nama
        val name = etGuitarName.text.toString().trim()
        if (name.isEmpty()) {
            tvErrorName.visibility = View.VISIBLE
            etGuitarName.setBackgroundResource(R.drawable.bg_input_error)
            isValid = false
        } else {
            tvErrorName.visibility = View.GONE
            etGuitarName.setBackgroundResource(R.drawable.bg_input_normal)
        }

        // Validasi Kategori
        if (selectedCategoryId == -1) {
            tvErrorCategory.visibility = View.VISIBLE
            spinnerCategory.setBackgroundResource(R.drawable.bg_input_error)
            isValid = false
        } else {
            tvErrorCategory.visibility = View.GONE
            spinnerCategory.setBackgroundResource(R.drawable.bg_input_normal)
        }

        // Validasi Harga
        val price = etGuitarPrice.text.toString().trim()
        if (price.isEmpty()) {
            etGuitarPrice.error = "Harga wajib diisi"
            isValid = false
        }

        // Validasi Deskripsi
        val description = etDescription.text.toString().trim()
        if (description.isEmpty()) {
            etDescription.error = "Deskripsi wajib diisi"
            isValid = false
        }

        // Validasi Spesifikasi (Opsional: Cek apakah ada yang kosong di row)
        // Di sini kita sudah memastikan minimal ada 1 row lewat logika delete

        return isValid
    }

    private fun saveGuitar() {
        // Collect data
        val name = etGuitarName.text.toString().trim()
        val priceStr = etGuitarPrice.text.toString().trim()
        val price = if (priceStr.isEmpty()) 0.0 else priceStr.toDouble()
        val description = etDescription.text.toString().trim()

        // Format specification string
        val specsBuilder = StringBuilder()
        for (i in 0 until layoutSpecificationsContainer.childCount) {
            val specView = layoutSpecificationsContainer.getChildAt(i)
            val etKey = specView.findViewById<EditText>(R.id.etSpecKey)
            val etValue = specView.findViewById<EditText>(R.id.etSpecValue)

            val key = etKey.text.toString().trim()
            val value = etValue.text.toString().trim()

            if (key.isNotEmpty() && value.isNotEmpty()) {
                if (specsBuilder.isNotEmpty()) specsBuilder.append(", ")
                specsBuilder.append("$key: $value")
            }
        }

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                // Save image to internal storage
                var imagePath = ""
                selectedImageUri?.let { uri ->
                    imagePath = copyImageToInternalStorage(uri)
                }

                val guitar = GuitarEntity(
                    name = name,
                    categoryId = selectedCategoryId,
                    price = price,
                    description = description,
                    specification = specsBuilder.toString(),
                    image = imagePath
                )

                val db = AppDatabase.getDatabase(requireContext())
                db.guitarDao().insertGuitar(guitar)

                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Gitar berhasil ditambahkan", Toast.LENGTH_SHORT).show()
                    parentFragmentManager.popBackStack()
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Gagal menyimpan gitar: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun copyImageToInternalStorage(uri: Uri): String {
        val inputStream = requireContext().contentResolver.openInputStream(uri)
        val fileName = "guitar_${UUID.randomUUID()}.jpg"
        val file = File(requireContext().filesDir, fileName)
        val outputStream = FileOutputStream(file)

        inputStream?.use { input ->
            outputStream.use { output ->
                input.copyTo(output)
            }
        }

        return file.absolutePath
    }

    // Helper to save bitmap from camera to temp file
    private fun saveBitmapToTempFile(bitmap: Bitmap): Uri {
        val file = File(requireContext().cacheDir, "temp_image_${System.currentTimeMillis()}.jpg")
        val out = FileOutputStream(file)
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, out)
        out.flush()
        out.close()
        return Uri.fromFile(file)
    }
}
