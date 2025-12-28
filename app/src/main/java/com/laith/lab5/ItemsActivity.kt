package com.laith.lab5

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class ItemsActivity : AppCompatActivity() {

    private lateinit var itemsRecyclerView: RecyclerView
    private val itemsList = ArrayList<Item>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_items)

        itemsRecyclerView = findViewById(R.id.items_list)
        itemsRecyclerView.layoutManager = LinearLayoutManager(this)

        // Sample items — image names must match drawable filenames (without extension)
        // Make sure files sofa_light.png, kitchen.png, lamp.png are placed into res/drawable/
        itemsList.add(Item(1, "sofa_light", "Sofa Light", "Краткое описание дивана", "Полное описание дивана", 25000))
        itemsList.add(Item(2, "kitchen", "Kitchen Set", "Краткое описание кухни", "Полное описание кухни", 45000))
        itemsList.add(Item(3, "lamp", "Modern Lamp", "Краткое описание лампы", "Полное описание лампы", 3200))

        val adapter = ItemsAdapter(itemsList, this)
        itemsRecyclerView.adapter = adapter
    }
}
