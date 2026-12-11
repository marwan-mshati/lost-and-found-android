package com.example.finalproject

import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.finalproject.databinding.ActivityItemDetailBinding
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class ItemDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityItemDetailBinding
    private var originalItem: LostFoundItem? = null
    private var isOwner = false
    private val dbRef = FirebaseDatabase.getInstance().getReference("items")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityItemDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        originalItem = intent.getSerializableExtra("item") as? LostFoundItem
        if (originalItem == null) {
            Toast.makeText(this, "Item not found", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        displayItem(originalItem!!)
        isOwner = originalItem?.userId == FirebaseAuth.getInstance().currentUser?.uid

        if (isOwner && !originalItem!!.isResolved) {
            binding.btnResolve.visibility = android.view.View.VISIBLE
        }

        binding.btnResolve.setOnClickListener {
            showResolveDialog()
        }
    }

    private fun displayItem(item: LostFoundItem) {
        binding.detailTitle.text = item.title
        binding.detailDescription.text = item.description
        binding.detailDate.text = "Date: ${item.date}"
        binding.detailLocation.text = "Location: ${item.location}"
        binding.detailCategory.text = "Category: ${item.category}"
        binding.detailContact.text = "Contact: ${item.contact}"

        try {
            Glide.with(this)
                .load(Uri.parse(item.imageUrl))
                .placeholder(R.drawable.ic_launcher_background)
                .error(R.drawable.ic_launcher_background)
                .into(binding.detailImage)
        } catch (e: SecurityException) {
            Toast.makeText(this, "Unable to load image", Toast.LENGTH_SHORT).show()
        }
    }


    private fun showResolveDialog() {
        AlertDialog.Builder(this)
            .setTitle("Mark as Resolved")
            .setMessage("Are you sure you want to mark this item as resolved?")
            .setPositiveButton("Yes") { _, _ ->
                markItemResolved()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun markItemResolved() {
        val itemId = originalItem?.id ?: return
        dbRef.child(itemId).child("isResolved").setValue(true)
            .addOnSuccessListener {
                Snackbar.make(binding.root, "Item marked as resolved", Snackbar.LENGTH_LONG)
                    .setAction("Undo") {
                        dbRef.child(itemId).child("isResolved").setValue(false)
                    }
                    .show()
                binding.btnResolve.visibility = android.view.View.GONE
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to update", Toast.LENGTH_SHORT).show()
            }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
