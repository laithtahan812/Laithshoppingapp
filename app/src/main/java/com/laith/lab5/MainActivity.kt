package com.laith.lab5

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    private var etLogin: EditText? = null
    private var etEmail: EditText? = null
    private var etPass: EditText? = null
    private var btnReg: Button? = null
    private var tvTitle: TextView? = null
    private var lvUsers: ListView? = null
    private var linkToAuth: TextView? = null

    private var bottomNav: BottomNavigationView? = null

    companion object {
        private const val PREFS_NAME = "app_prefs"
        private const val KEY_LOGGED_IN = "logged_in"
    }

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val loggedIn = prefs.getBoolean(KEY_LOGGED_IN, false)
        val showRegistration = intent.getBooleanExtra("show_registration", false)

        // ONLY redirect to AuthActivity if:
        // - the user is not logged in
        // - AND this activity was not opened specifically for registration
        if (!loggedIn && !showRegistration) {
            startActivity(Intent(this, AuthActivity::class.java))
            finish()
            return
        }

        // load views
        fun find(idName: String): Int = resources.getIdentifier(idName, "id", packageName)

        tvTitle = findViewById(find("tvTitle")) as? TextView
        etLogin = findViewById(find("etLogin")) as? EditText
        etEmail = findViewById(find("etEmail")) as? EditText
        etPass = findViewById(find("etPass")) as? EditText
        btnReg = findViewById(find("btnReg")) as? Button
        lvUsers = findViewById(find("lvUsers")) as? ListView
        linkToAuth = findViewById(find("linkToAuth")) as? TextView

        bottomNav = findViewById(find("bottom_nav"))
        val fragmentContainerExists = find("fragment_container") != 0

        if (bottomNav != null && fragmentContainerExists) {
            setupBottomNav()
            if (savedInstanceState == null) {
                replaceFragment(ShopFragment())
                bottomNav?.selectedItemId = find("nav_shop")
            }
        } else {
            setupRegistrationUi()
        }
    }

    private fun setupBottomNav() {
        bottomNav?.setOnItemSelectedListener { item ->
            val frag: Fragment? = when (item.itemId) {
                resources.getIdentifier("nav_shop", "id", packageName) -> ShopFragment()
                resources.getIdentifier("nav_cart", "id", packageName) -> CartFragment()
                resources.getIdentifier("nav_settings", "id", packageName) -> SettingsFragment()
                resources.getIdentifier("nav_history", "id", packageName) -> HistoryFragment()
                else -> null
            }
            if (frag != null) {
                replaceFragment(frag)
                true
            } else false
        }
    }

    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(resources.getIdentifier("fragment_container", "id", packageName), fragment)
            .commit()
    }

    private fun setupRegistrationUi() {
        if (etLogin == null || etEmail == null || etPass == null || btnReg == null || lvUsers == null) return

        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        btnReg?.setOnClickListener {
            val login = etLogin?.text.toString().trim()
            val email = etEmail?.text.toString().trim()
            val pass = etPass?.text.toString().trim()

            if (login.isEmpty() || email.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            try {
                val db = DbHelper(this)
                db.addUser(User(login = login, email = email, password = pass))

            } catch (e: Exception) {}

            // mark as logged in
            prefs.edit().putBoolean(KEY_LOGGED_IN, true).apply()

            // restart app into main UI
            val i = Intent(this, MainActivity::class.java)
            i.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(i)
            finish()
        }

        linkToAuth?.setOnClickListener {
            startActivity(Intent(this, AuthActivity::class.java))
            finish()
        }
    }
}
