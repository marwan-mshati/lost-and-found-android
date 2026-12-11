package com.example.finalproject

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class ItemAdapter(
    private var items: List<LostFoundItem>,
    private val onFavoriteClick: (LostFoundItem) -> Unit,
    private val onItemClick: (LostFoundItem) -> Unit,
    private val colorByType: Boolean = false
) : RecyclerView.Adapter<ItemAdapter.ItemViewHolder>() {

    inner class ItemViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val image: ImageView = view.findViewById(R.id.itemImage)
        val title: TextView = view.findViewById(R.id.itemTitle)
        val location: TextView = view.findViewById(R.id.itemLocation)
        val category: TextView = view.findViewById(R.id.itemCategory)
        val date: TextView = view.findViewById(R.id.itemDate)
        val favoriteIcon: ImageView = view.findViewById(R.id.favIcon)
        val container: View = view // Use root view for background change
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_card, parent, false)
        return ItemViewHolder(view)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: ItemViewHolder, position: Int) {
        val item = items[position]

        holder.title.text = item.title
        holder.location.text = item.location
        holder.category.text = item.category
        holder.date.text = item.date

        Glide.with(holder.image.context)
            .load(item.imageUrl)
            .placeholder(R.drawable.ic_launcher_background)
            .into(holder.image)

        holder.favoriteIcon.setImageResource(
            if (FavoritesManager.isFavorited(item.id)) R.drawable.ic_star_filled
            else android.R.drawable.btn_star_big_off
        )

        holder.favoriteIcon.setOnClickListener {
            onFavoriteClick(item)
        }

        holder.itemView.setOnClickListener {
            onItemClick(item)
        }

        if (colorByType) {
            val backgroundColor = if (item.itemType.lowercase() == "lost") {
                Color.parseColor("#FFCDD2")
            } else {
                Color.parseColor("#C8E6C9")
            }
            holder.container.setBackgroundColor(backgroundColor)
        }
    }

    fun updateList(newList: List<LostFoundItem>) {
        items = newList
        notifyDataSetChanged()
    }
}
