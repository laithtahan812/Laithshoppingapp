package com.laith.lab5

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ProductsAdapter(
    private val ctx: Context,
    private val items: List<Product>,
    private val onViewClick: ((Product) -> Unit)? = null
) : RecyclerView.Adapter<ProductsAdapter.VH>() {

    inner class VH(view: View) : RecyclerView.ViewHolder(view) {
        val iv: ImageView = view.findViewById(R.id.ivProductImage)
        val tvName: TextView = view.findViewById(R.id.tvProductName)
        val tvDesc: TextView = view.findViewById(R.id.tvProductDesc)
        val tvPrice: TextView = view.findViewById(R.id.tvProductPrice)
        val btnView: Button = view.findViewById(R.id.btnView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(ctx).inflate(R.layout.item_product, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val p = items[position]
        holder.iv.setImageResource(p.imageRes)
        holder.tvName.text = p.name
        holder.tvDesc.text = p.description
        // عرض السعر مع رمز العملة روبل
        holder.tvPrice.text = String.format("%.0f ₽", p.price)
        holder.btnView.setOnClickListener { onViewClick?.invoke(p) }
    }

    override fun getItemCount(): Int = items.size
}
