package com.example.finalproject

import android.app.*
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glide
import com.example.finalproject.databinding.ActivityAddItemBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import java.text.SimpleDateFormat
import java.util.*

class AddItemActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddItemBinding
    private lateinit var sharedPref: SharedPreferences
    private var imageUri: Uri? = null
    private var itemType: String = "found"
    private val PERMISSION_CODE = 1002

    private val mapLocationPicker = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val locationName = result.data?.getStringExtra("location_name")
            binding.tvPickedLocation.text = locationName ?: "No location returned"
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddItemBinding.inflate(layoutInflater)
        setContentView(binding.root)

        itemType = intent.getStringExtra("type") ?: "found"
        sharedPref = getSharedPreferences("unsent_form", MODE_PRIVATE)

        requestStoragePermission()
        setupCategoryDropdown()
        setupDatePicker()
        restoreCachedForm()

        binding.btnSelectImage.setOnClickListener { selectImage() }

        binding.btnPickFromMap.setOnClickListener {
            val intent = Intent(this, SelectLocationActivity::class.java)
            mapLocationPicker.launch(intent)
        }

        binding.btnSubmit.setOnClickListener {
            if (validateForm()) uploadImageAndSaveItem()
        }
    }

    private fun requestStoragePermission() {
        if (Build.VERSION.SDK_INT >= 33) {
            if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.READ_MEDIA_IMAGES)
                != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(android.Manifest.permission.READ_MEDIA_IMAGES),
                    PERMISSION_CODE
                )
            }
        } else {
            if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.READ_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(android.Manifest.permission.READ_EXTERNAL_STORAGE),
                    PERMISSION_CODE
                )
            }
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERMISSION_CODE) {
            if ((grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED)) {
                Toast.makeText(this, "Storage permission granted", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Permission denied. You cannot select images.", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun setupCategoryDropdown() {
        val categories = listOf("Electronics", "Pets", "Documents", "Clothing", "Jewelry", "Other")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, categories)
        binding.spinnerCategory.adapter = adapter
    }

    private fun setupDatePicker() {
        val calendar = Calendar.getInstance()
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)

        binding.btnDate.setOnClickListener {
            DatePickerDialog(this, { _, year, month, day ->
                calendar.set(year, month, day)
                binding.btnDate.text = formatter.format(calendar.time)
            },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
    }

    private fun selectImage() {
        val intent = Intent(Intent.ACTION_GET_CONTENT)
        intent.type = "image/*"
        intent.putExtra(Intent.EXTRA_LOCAL_ONLY, true)
        startActivityForResult(intent, 1001)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 1001 && resultCode == RESULT_OK) {
            imageUri = data?.data
            try {
                binding.imagePreview.setImageURI(imageUri)
            } catch (e: SecurityException) {
                Toast.makeText(this, "Cannot load selected image.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun validateForm(): Boolean {
        return when {
            binding.editTitle.text.isNullOrBlank() ||
                    binding.editDescription.text.isNullOrBlank() ||
                    binding.editContact.text.isNullOrBlank() ||
                    binding.btnDate.text == "Select Date" ||
                    binding.editLocation.text.isNullOrBlank() ||
                    imageUri == null -> {
                Toast.makeText(this, "Please fill in all fields and select an image", Toast.LENGTH_SHORT).show()
                false
            }
            else -> true
        }
    }

    private fun uploadImageAndSaveItem() {
        val localImagePath = imageUri.toString()
        saveItemToDatabase(localImagePath)
    }

    private fun saveItemToDatabase(imageUrl: String) {
        val itemId = FirebaseDatabase.getInstance().getReference("items").push().key ?: return
        val item = LostFoundItem(
            id = itemId,
            title = binding.editTitle.text.toString(),
            description = binding.editDescription.text.toString(),
            itemType = itemType,
            date = binding.btnDate.text.toString(),
            location = binding.editLocation.text.toString(),
            category = binding.spinnerCategory.selectedItem.toString(),
            contact = binding.editContact.text.toString(),
            imageUrl = imageUrl,
            userId = FirebaseAuth.getInstance().currentUser?.uid ?: "",
            isResolved = false
        )

        FirebaseDatabase.getInstance().getReference("items")
            .child(itemId)
            .setValue(item)
            .addOnSuccessListener {
                clearCachedForm()
                checkAndNotifyIfMatch(item)
                Toast.makeText(this, "Item submitted!", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to save item", Toast.LENGTH_SHORT).show()
            }
    }

    override fun onPause() {
        super.onPause()
        with(sharedPref.edit()) {
            putString("title", binding.editTitle.text.toString())
            putString("description", binding.editDescription.text.toString())
            putString("date", binding.btnDate.text.toString())
            putString("location", binding.editLocation.text.toString())
            putInt("categoryIndex", binding.spinnerCategory.selectedItemPosition)
            putString("contact", binding.editContact.text.toString())
            apply()
        }
    }

    private fun restoreCachedForm() {
        binding.editTitle.setText(sharedPref.getString("title", ""))
        binding.editDescription.setText(sharedPref.getString("description", ""))
        val savedDate = sharedPref.getString("date", "")
        if (!savedDate.isNullOrEmpty()) binding.btnDate.text = savedDate
        binding.editLocation.setText(sharedPref.getString("location", ""))
        binding.spinnerCategory.setSelection(sharedPref.getInt("categoryIndex", 0))
        binding.editContact.setText(sharedPref.getString("contact", ""))
    }

    private fun clearCachedForm() {
        sharedPref.edit().clear().apply()
    }

    private fun checkAndNotifyIfMatch(item: LostFoundItem) {
        if (item.itemType.lowercase() != "found") return

        val lostRef = FirebaseDatabase.getInstance().getReference("items")
        lostRef.get().addOnSuccessListener { snapshot ->
            for (child in snapshot.children) {
                val lostItem = child.getValue(LostFoundItem::class.java)
                if (
                    lostItem?.itemType?.lowercase() == "lost" &&
                    lostItem.category.equals(item.category, ignoreCase = true) &&
                    lostItem.location.equals(item.location, ignoreCase = true)
                ) {
                    showLocalNotification("Match Found!", "Someone found a ${item.category} in ${item.location}")
                    break
                }
            }
        }
    }

    private fun showLocalNotification(title: String, message: String) {
        val channelId = "match_channel"
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId, "Match Notifications",
                NotificationManager.IMPORTANCE_HIGH
            )
            manager.createNotificationChannel(channel)
        }

        val builder = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)

        manager.notify(1, builder.build())
    }
}
