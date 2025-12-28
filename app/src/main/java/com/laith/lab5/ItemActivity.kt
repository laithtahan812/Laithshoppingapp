package com.laith.lab5

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

/**
 * ItemActivity — просмотр детали товара.
 * Здесь нет реальной системы оплаты, только симуляция
 * с красивым финальным окном.
 */
class ItemActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_item)

        // UI элементы
        val titleView: TextView = findViewById(R.id.item_title)
        val fullDescView: TextView = findViewById(R.id.item_full_desc)
        val imageView: ImageView = findViewById(R.id.item_image)
        val priceView: TextView = findViewById(R.id.item_price)
        val buyButton: Button = findViewById(R.id.item_buy_button)

        // Получаем данные из Intent
        val title = intent.getStringExtra("item_title") ?: "No title"
        val fullDesc = intent.getStringExtra("item_full_desc") ?: "No description"
        val imageName = intent.getStringExtra("item_image") ?: ""
        val price = intent.getIntExtra("item_price", 0)

        // Заполняем UI
        titleView.text = title
        fullDescView.text = fullDesc
        priceView.text = "$price ₽"

        if (imageName.isNotEmpty()) {
            val imageId = resources.getIdentifier(imageName, "drawable", packageName)
            if (imageId != 0) {
                imageView.setImageResource(imageId)
            } else {
                imageView.setImageResource(R.drawable.ic_launcher_background)
            }
        } else {
            imageView.setImageResource(R.drawable.ic_launcher_background)
        }

        // Нажатие на "Купить"
        buyButton.setOnClickListener {
            if (price <= 0) {
                Toast.makeText(
                    this,
                    "Невозможно оплатить товар с нулевой ценой",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            // Диалог подтверждения
            AlertDialog.Builder(this)
                .setTitle("Подтвердить оплату")
                .setMessage("Оплатить товар \"$title\" за $price ₽?")
                .setNegativeButton("Отмена", null)
                .setPositiveButton("Оплатить") { _, _ ->
                    // Имитация успешной оплаты
                    simulatePaymentSuccess(title, price)
                }
                .show()
        }

        // Кнопка "назад" в action bar
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
    }

    /**
     * Имитация успешной оплаты.
     * Показываем красивое финальное окно в центре экрана.
     */
    private fun simulatePaymentSuccess(title: String, price: Int) {
        // Маскированная карта (как будто пользователь платил картой)
        val maskedCard = "**** **** **** 1234"

        val message = """
            Товар: "$title"
            
            Способ оплаты: карта $maskedCard
            
            Итоговая сумма: $price ₽
        """.trimIndent()

        val dialog = AlertDialog.Builder(this)
            .setTitle("Оплата успешно завершена")
            .setMessage(message)
            .setPositiveButton("Ок") { d, _ -> d.dismiss() }
            .create()

        // Используем фон dialog_bg, который ты создал в res/drawable/dialog_bg.xml
        dialog.window?.setBackgroundDrawableResource(R.drawable.dialog_bg)

        dialog.show()

        // Лог и маленький Toast (можешь удалить если не нужен)
        Log.d("PAY_SIM", "Payment simulated for item: $title, price: $price")
        Toast.makeText(
            this,
            "Оплата успешно завершена (симуляция). Спасибо!",
            Toast.LENGTH_SHORT
        ).show()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
