package com.laith.lab5


import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ItemsAdapter(
    private val items: List<Item>,
    private val context: Context
) : RecyclerView.Adapter<ItemsAdapter.MyViewHolder>() {

    inner class MyViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imageView: ImageView = itemView.findViewById(R.id.item_list_image)
        val titleView: TextView = itemView.findViewById(R.id.item_list_title)
        val descView: TextView = itemView.findViewById(R.id.item_list_description)
        val priceView: TextView = itemView.findViewById(R.id.item_list_price)
        val button: Button? = itemView.findViewById(R.id.item_list_button) // nullable in case layout doesn't have it yet
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_in_list, parent, false)
        return MyViewHolder(view)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val item = items[position]
        holder.titleView.text = item.title
        holder.descView.text = item.shortDesc
        holder.priceView.text = "${item.price} ₽"

        // Find drawable by name (item.image holds the drawable name without extension)
        val imageId = context.resources.getIdentifier(item.image, "drawable", context.packageName)
        if (imageId != 0) {
            holder.imageView.setImageResource(imageId)
        } else {
            holder.imageView.setImageResource(R.drawable.ic_launcher_background)
        }

        // Prepare intent factory to avoid repeating code
        val makeIntent: () -> Intent = {
            Intent(context, ItemActivity::class.java).apply {
                putExtra("item_title", item.title)
                putExtra("item_full_desc", item.fullDesc)
                putExtra("item_image", item.image)
                putExtra("item_price", item.price)
            }
        }

        // Button click (if button exists in layout)
        holder.button?.setOnClickListener {
            val intent = makeIntent()
            context.startActivity(intent)
        }

        // Also make whole item clickable (optional)
        holder.itemView.setOnClickListener {
            val intent = makeIntent()
            context.startActivity(intent)
        }
    }
}
