package com.example.finalproject

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.finalproject.databinding.ActivityFavoritesBinding
import com.google.firebase.database.*

class FavoritesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFavoritesBinding
    private lateinit var adapter: ItemAdapter
    private lateinit var databaseRef: DatabaseReference
    private val favoritesList = ArrayList<LostFoundItem>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFavoritesBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Favorites"

        FavoritesManager.init(this)

        adapter = ItemAdapter(
            favoritesList,
            onFavoriteClick = { item ->
                FavoritesManager.removeFavorite(item.id)
                loadFavorites()
            },
            onItemClick = { item ->
                val intent = android.content.Intent(this, ItemDetailActivity::class.java)
                intent.putExtra("item", item)
                startActivity(intent)
            },
            colorByType = true // Enable colored backgrounds for lost/found distinction
        )

        binding.favRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.favRecyclerView.adapter = adapter

        databaseRef = FirebaseDatabase.getInstance().getReference("items")
        loadFavorites()
    }

    private fun loadFavorites() {
        val favoriteIds = FavoritesManager.getFavorites()
        favoritesList.clear()

        databaseRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                for (snap in snapshot.children) {
                    val item = snap.getValue(LostFoundItem::class.java)
                    if (item != null && favoriteIds.contains(item.id)) {
                        favoritesList.add(item)
                    }
                }
                adapter.updateList(favoritesList)
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@FavoritesActivity, "Failed to load favorites", Toast.LENGTH_SHORT).show()
            }
        })
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
