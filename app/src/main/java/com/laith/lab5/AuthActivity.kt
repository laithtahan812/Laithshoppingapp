package com.laith.lab5

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class AuthActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_auth)

        val etLogin = findViewById<EditText>(R.id.etLogin)
        val etPass = findViewById<EditText>(R.id.etPass)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val linkToRegister = findViewById<TextView>(R.id.linkToRegister)

        btnLogin.setOnClickListener {
            val login = etLogin.text.toString().trim()
            val pass = etPass.text.toString().trim()
            if (login.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, getString(R.string.toast_empty), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val db = DbHelper(this)
            val user = db.getUser(login, pass)
            if (user != null) {
                // فقط عند نجاح التحقق نقصِّد logged_in = true
                val prefs = getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
                prefs.edit().putBoolean("logged_in", true).apply()

                // اذهب إلى MainActivity (التي ستحمل bottom nav و Shop)
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            } else {
                // استخدم نص مورد (نضيفه في strings.xml) أو النص الوارد هنا
                Toast.makeText(this, getString(R.string.invalid_login_password), Toast.LENGTH_SHORT).show()
            }
        }

        // افتح صفحة التسجيل
        linkToRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }
}
