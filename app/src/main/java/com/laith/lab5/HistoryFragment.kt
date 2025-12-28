package com.laith.lab5

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class HistoryFragment : Fragment() {

    private lateinit var rv: RecyclerView
    private lateinit var adapter: OrdersAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val v = inflater.inflate(R.layout.fragment_history, container, false)
        rv = v.findViewById(R.id.rvHistory)
        rv.layoutManager = LinearLayoutManager(requireContext())

        adapter = OrdersAdapter(CartRepository.getOrdersSnapshot()) { order ->
            // عند الضغط Refund نحاول تنفيذ refund من الريبو
            val ok = CartRepository.refund(order.id)
            // يمكنك عرض Toast حسب النتيجة
            // Toast.makeText(requireContext(), if (ok) "Refund done" else "Already refunded", Toast.LENGTH_SHORT).show()
            // ومن ثم تحديث القائمة
            adapter.update(CartRepository.getOrdersSnapshot())
        }
        rv.adapter = adapter

        return v
    }
}
