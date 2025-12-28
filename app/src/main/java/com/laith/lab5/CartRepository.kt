package com.laith.lab5

import java.util.concurrent.atomic.AtomicInteger

object CartRepository {
    // قائمة عناصر السلة (منتج + كمية) — المرجع الداخلي الذي يتشاركه الـ Adapter الآن
    private val cartItems: MutableList<CartItemModel> = mutableListOf()

    // "طلبات" تاريخية بسيطة
    private val orders = mutableListOf<Order>()
    private val orderIdGen = AtomicInteger(1)

    /**
     * احصل على المرجع لقائمة عناصر السلة (قابلة للتعديل مباشرة).
     * -> تم intentionally إعادة المرجع (وليس نسخة) لأن Adapter يعمل مباشرة على هذه القائمة.
     */
    fun getCartItems(): MutableList<CartItemModel> {
        return cartItems
    }

    /**
     * إضافة منتج: إذا موجود تزداد الكمية، وإلا تضيف عنصر جديد.
     */
    fun addProduct(p: Product, qty: Int = 1) {
        val idx = cartItems.indexOfFirst { it.product.id == p.id }
        if (idx >= 0) {
            cartItems[idx].qty += qty
        } else {
            cartItems.add(CartItemModel(product = p, qty = qty))
        }
    }

    /**
     * إزالة المنتج بالكامل حسب id
     */
    fun removeProduct(productId: Int) {
        val idx = cartItems.indexOfFirst { it.product.id == productId }
        if (idx >= 0) cartItems.removeAt(idx)
    }

    /**
     * تغيير الكمية بمقدار دلتا (+1 أو -1)
     */
    fun changeQuantityDelta(productId: Int, delta: Int) {
        val idx = cartItems.indexOfFirst { it.product.id == productId }
        if (idx >= 0) {
            val item = cartItems[idx]
            item.qty = (item.qty + delta).coerceAtLeast(0)
            if (item.qty == 0) cartItems.removeAt(idx)
        }
    }

    /**
     * احصل على الإجمالي كقيمة Double
     * استخدمنا qty.toDouble() لتجنب أي غموض في `sumOf` عند التعامل مع أعداد صحيحة/عشرية.
     */
    fun getTotal(): Double {
        return cartItems.sumOf { it.product.price * it.qty.toDouble() }
    }

    /**
     * تحويل السلة إلى "طلب" وحفظه في history، ثم تفريغ السلة.
     * يرجع الـ Order المنشأ.
     *
     * ملاحظة: يتم وضع date كـ timestamp (Long) لتوافق مع بقية الكود.
     * إن أردت تاريخ منسق كسلسلة نصية بدل الـ Long أخبرني وسأعدّله.
     */
    fun checkoutAndCreateOrder(): Order {
        val id = orderIdGen.getAndIncrement()
        val total = getTotal()
        val o = Order(
            id = id,
            items = cartItems.map { it.copy() },
            total = total,
            refunded = false,
            date = System.currentTimeMillis()
        )
        orders.add(0, o) // الأحدث أولاً
        cartItems.clear()
        return o
    }

    /**
     * مسح السلة بدون إنشاء طلب — مفيد بعد دفع حقيقي أو إعادة تهيئة.
     */
    fun clearCart() {
        cartItems.clear()
    }

    /**
     * استرجاع snapshot للطلبات (قائمة من Orders)
     */
    fun getOrdersSnapshot(): List<Order> {
        return orders.toList()
    }

    /**
     * عملية refund بسيطة: إذا لم تُردّ بعد ضع refunded=true وارجع true، وإلا false
     */
    fun refund(orderId: Int): Boolean {
        val idx = orders.indexOfFirst { it.id == orderId }
        if (idx >= 0) {
            val o = orders[idx]
            if (o.refunded) return false
            orders[idx] = o.copy(refunded = true)
            return true
        }
        return false
    }
}
