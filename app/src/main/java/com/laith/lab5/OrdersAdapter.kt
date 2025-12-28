package com.laith.lab5

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class OrdersAdapter(
    private var items: List<Order>,
    private val onRefund: (Order) -> Unit = {}
) : RecyclerView.Adapter<OrdersAdapter.VH>() {

    inner class VH(view: View) : RecyclerView.ViewHolder(view) {
        val tvId: TextView = view.findViewById(R.id.tvOrderId)
        val tvTotal: TextView = view.findViewById(R.id.tvOrderTotal)
        val tvDate: TextView = view.findViewById(R.id.tvOrderDate)
        val btnRefund: Button = view.findViewById(R.id.btnRefund)
    }

    private val dateFormatter = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_order, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val o = items[position]
        holder.tvId.text = o.id.toString()
        holder.tvTotal.text = "%.0f ₽".format(o.total)


        // o.date هو Long -> نحوله إلى نص مقروء
        val dateStr = try {
            dateFormatter.format(Date(o.date))
        } catch (ex: Exception) {
            // إذا حصل خطأ، عرض القيمة as fallback
            o.date.toString()
        }
        holder.tvDate.text = dateStr

        holder.btnRefund.isEnabled = !o.refunded
        holder.btnRefund.text = if (o.refunded) "Refunded" else "Refund"
        holder.btnRefund.setOnClickListener { onRefund(o) }
    }

    override fun getItemCount(): Int = items.size

    fun update(newItems: List<Order>) {
        items = newItems
        notifyDataSetChanged()
    }
}
