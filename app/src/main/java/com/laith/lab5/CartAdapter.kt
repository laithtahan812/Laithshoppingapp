package com.laith.lab5

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class CartAdapter(
    private val ctx: Context,
    private val items: MutableList<CartItemModel>,
    private val onPlus: ((CartItemModel) -> Unit)? = null,
    private val onMinus: ((CartItemModel) -> Unit)? = null
) : RecyclerView.Adapter<CartAdapter.VH>() {

    inner class VH(view: View) : RecyclerView.ViewHolder(view) {
        val iv: ImageView = view.findViewById(R.id.ivCartImage)
        val tvName: TextView = view.findViewById(R.id.tvCartName)
        val tvPrice: TextView = view.findViewById(R.id.tvCartPrice)
        val tvQty: TextView = view.findViewById(R.id.tvCartQty)
        val btnPlus: Button = view.findViewById(R.id.btnPlus)
        val btnMinus: Button = view.findViewById(R.id.btnMinus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(ctx).inflate(R.layout.item_cart, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]

        // امنع الاستثناء لو تغيرت القائمة خارجيًا
        holder.iv.setImageResource(item.product.imageRes)
        holder.tvName.text = item.product.name
        holder.tvPrice.text = String.format("%.0f ₽", item.product.price)
        holder.tvQty.text = item.qty.toString()

        holder.btnPlus.setOnClickListener {
            onPlus?.invoke(item)
            // notifyItemChanged على الموضع الحالي (أمن لو بقي)
            notifyItemChangedIfValid(position)
        }

        holder.btnMinus.setOnClickListener {
            onMinus?.invoke(item)
            // قد يكون العنصر أُزيل من القائمة (qty==0). نتحقق.
            if (position < items.size && items.getOrNull(position)?.product?.id != item.product.id) {
                // احتمال أن العنصر تغير ترتيبه — طلب إعادة تحميل الشاملة
                notifyDataSetChanged()
            } else {
                notifyItemChangedIfValid(position)
            }
        }
    }

    private fun notifyItemChangedIfValid(position: Int) {
        if (position in 0 until items.size) notifyItemChanged(position) else notifyDataSetChanged()
    }

    override fun getItemCount(): Int = items.size

    // --- دوال مساعدة للتحديث من الفراجمنت أو repository ---

    /** حدّث عنصر واحد (بحث حسب product.id) */
    fun updateItem(item: CartItemModel) {
        val idx = items.indexOfFirst { it.product.id == item.product.id }
        if (idx >= 0) {
            items[idx] = item
            notifyItemChanged(idx)
        }
    }

    /** احذف عنصر حسب productId */
    fun removeItemByProductId(productId: Int) {
        val idx = items.indexOfFirst { it.product.id == productId }
        if (idx >= 0) {
            items.removeAt(idx)
            notifyItemRemoved(idx)
            notifyItemRangeChanged(idx, items.size)
        }
    }

    /**
     * استبدال كامل لقائمwة العناصر — دالة تُستخدم عند إعادة تحميل السلة كلها (مثلاً بعد Checkout).
     * تمرير نتائج CartRepository.getCartItems()
     */
    fun update(newItems: List<CartItemModel>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }
}
