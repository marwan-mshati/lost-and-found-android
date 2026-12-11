package com.example.finalproject

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.*
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.finalproject.databinding.FragmentHomeBinding
import com.google.firebase.database.*

class HomeFragment : Fragment() {

    private lateinit var binding: FragmentHomeBinding
    private lateinit var adapter: ItemAdapter
    private lateinit var itemList: ArrayList<LostFoundItem>
    private lateinit var databaseRef: DatabaseReference
    private var currentView: String = "found"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentHomeBinding.inflate(inflater, container, false)

        FavoritesManager.init(requireContext())

        databaseRef = FirebaseDatabase.getInstance().getReference("items")

        itemList = ArrayList()
        adapter = ItemAdapter(itemList,
            onFavoriteClick = { item ->
                toggleFavorite(item)
            },
            onItemClick = { item ->
                val intent = Intent(requireContext(), ItemDetailActivity::class.java)
                intent.putExtra("item", item)
                startActivity(intent)
            }
        )

        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter

        binding.toggleGroup.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                currentView = if (checkedId == binding.btnLost.id) "lost" else "found"
                loadItems()
            }
        }

        binding.searchBar.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                filterList(s.toString())
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        binding.addItemBtn.setOnClickListener {
            val intent = Intent(requireContext(), AddItemActivity::class.java)
            intent.putExtra("type", currentView)
            startActivity(intent)
        }

        binding.favoritesBtn.setOnClickListener {
            val intent = Intent(requireContext(), FavoritesActivity::class.java)
            startActivity(intent)
        }

        binding.btnProfile.setOnClickListener {
            val intent = Intent(requireContext(), ProfileActivity::class.java)
            startActivity(intent)
        }


        binding.btnFound.isChecked = true
        loadItems()

        return binding.root
    }

    private fun loadItems() {
        databaseRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                itemList.clear()
                for (snap in snapshot.children) {
                    val item = snap.getValue(LostFoundItem::class.java)
                    if (item != null && item.itemType.lowercase() == currentView) {
                        itemList.add(item)
                    }
                }
                adapter.updateList(itemList)
            }

            override fun onCancelled(error: DatabaseError) {
            }
        })
    }

    private fun filterList(query: String) {
        val filtered = itemList.filter {
            it.title.contains(query, ignoreCase = true) ||
                    it.location.contains(query, ignoreCase = true) ||
                    it.category.contains(query, ignoreCase = true)
        }
        adapter.updateList(ArrayList(filtered))
    }

    private fun toggleFavorite(item: LostFoundItem) {
        if (FavoritesManager.isFavorited(item.id)) {
            FavoritesManager.removeFavorite(item.id)
        } else {
            FavoritesManager.addFavorite(item.id)
        }
        adapter.notifyDataSetChanged()
    }
}
