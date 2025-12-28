package com.laith.lab5

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class CartFragment : Fragment() {

    private lateinit var rv: RecyclerView
    private lateinit var tvTotal: TextView
    private lateinit var btnCheckout: Button
    private lateinit var adapter: CartAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_cart, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        rv = view.findViewById(R.id.rvCart)
        tvTotal = view.findViewById(R.id.tvTotal)
        btnCheckout = view.findViewById(R.id.btnCheckout)

        rv.layoutManager = LinearLayoutManager(requireContext())

        val initialItems = CartRepository.getCartItems().toMutableList()

        adapter = CartAdapter(
            ctx = requireContext(),
            items = initialItems,
            onPlus = { item ->
                item.qty += 1
                CartRepository.changeQuantityDelta(item.product.id, +1)
                adapter.updateItem(item)
                refreshTotal()
            },
            onMinus = { item ->
                if (item.qty > 1) {
                    item.qty -= 1
                    CartRepository.changeQuantityDelta(item.product.id, -1)
                    adapter.updateItem(item)
                } else {
                    CartRepository.removeProduct(item.product.id)
                    adapter.removeItemByProductId(item.product.id)
                }
                refreshTotal()
            }
        )

        rv.adapter = adapter
        refreshTotal()

        // ===============================
        //   PAYMENT CONFIRMATION WINDOW
        // ===============================
        btnCheckout.setOnClickListener {
            val total = CartRepository.getTotal()

            if (total <= 0.0) {
                android.widget.Toast.makeText(
                    requireContext(),
                    "Корзина пуста",
                    android.widget.Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            // OPEN PAYMENT DIALOG
            val dialog = PaymentDialogFragment.newInstance(total) {
                // Called AFTER successful payment
                adapter.update(CartRepository.getCartItems())
                refreshTotal()
            }

            dialog.show(parentFragmentManager, "payment_dialog")
        }
    }

    private fun refreshTotal() {
        val total = CartRepository.getTotal()
        tvTotal.text = String.format("%.0f ₽", total)
    }
}
