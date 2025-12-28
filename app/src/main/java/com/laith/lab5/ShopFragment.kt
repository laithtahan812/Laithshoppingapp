package com.laith.lab5

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class ShopFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_shop, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val rv = view.findViewById<RecyclerView>(R.id.rvProducts)
        rv.layoutManager = LinearLayoutManager(requireContext())

        // تأكد من أن الأسماء هنا تطابق أسماء ملفات drawable (بدون .jpg)
        val sampleProducts = listOf(
            Product(1, "Lamp", "Настольная лампа в скандинавском стиле", 2990.0, R.drawable.lamp),
            Product(2, "Kitchen set", "Современная кухня со шкафами", 11990.0, R.drawable.kitchen_set),
            Product(3, "Sofa light", "Удобный светлый диван", 8150.0, R.drawable.sofa_light),
            Product(4, "Coffee table", "Деревянный журнальный столик", 4200.0, R.drawable.coffee_table),
            Product(5, "Dining chairs (set of 2)", "Набор из 2 стульев для кухни", 3990.0, R.drawable.dining_set),
            Product(6, "Armchair White", "Комфортное кресло-качалка", 5200.0, R.drawable.chair_white)
        )

        val adapter = ProductsAdapter(requireContext(), sampleProducts) { product ->
            // عند الضغط Add — أضفه للسلة
            CartRepository.addProduct(product)
            // يظهر Toast صغير (اختياري)
            android.widget.Toast.makeText(requireContext(), "${product.name} добавлен в корзину", android.widget.Toast.LENGTH_SHORT).show()
        }

        rv.adapter = adapter
    }
}
