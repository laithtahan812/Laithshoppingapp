package com.laith.lab5

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatDelegate
import androidx.appcompat.widget.SwitchCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException

class SettingsFragment : Fragment() {

    private lateinit var prefs: SharedPreferences
    private lateinit var ivProfile: ImageView
    private lateinit var btnChangePhoto: Button
    private lateinit var etUsername: EditText
    private lateinit var etPhone: EditText
    private lateinit var switchTheme: SwitchCompat
    private lateinit var spinnerLang: Spinner
    private lateinit var btnSaveProfile: Button
    private lateinit var btnLogout: Button
    private lateinit var btnDelete: Button

    companion object {
        private const val PREFS_NAME = "app_prefs"
        private const val KEY_THEME_DARK = "theme_dark"
        private const val KEY_LANGUAGE = "app_lang"
        private const val KEY_PROFILE_NAME = "profile_name"
        private const val KEY_PROFILE_PHONE = "profile_phone"
        private const val KEY_PROFILE_PHOTO_URI = "profile_photo_uri"
        private const val KEY_LOGGED_IN = "logged_in"
        private const val TAG = "SettingsFragment"
    }

    private val pickImage =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            uri?.let { selected ->
                lifecycleScope.launch {
                    try {
                        val bitmap = loadBitmapFromUri(selected)
                        bitmap?.let {
                            ivProfile.setImageBitmap(it)
                            prefs.edit().putString(KEY_PROFILE_PHOTO_URI, selected.toString()).apply()
                        } ?: run {
                            Toast.makeText(requireContext(), getString(R.string.toast_image_error), Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "Failed to load picked image", e)
                        Toast.makeText(requireContext(), getString(R.string.toast_image_error), Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        prefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return inflater.inflate(R.layout.fragment_settings, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        ivProfile = view.findViewById(R.id.ivProfile)
        btnChangePhoto = view.findViewById(R.id.btnChangePhoto)
        etUsername = view.findViewById(R.id.etUsername)
        etPhone = view.findViewById(R.id.etPhone)
        btnSaveProfile = view.findViewById(R.id.btnSaveProfile)
        switchTheme = view.findViewById(R.id.switchTheme)
        spinnerLang = view.findViewById(R.id.spinnerLang)
        btnLogout = view.findViewById(R.id.btnLogout)
        btnDelete = view.findViewById(R.id.btnDelete)

        etUsername.setText(prefs.getString(KEY_PROFILE_NAME, ""))
        etPhone.setText(prefs.getString(KEY_PROFILE_PHONE, ""))

        prefs.getString(KEY_PROFILE_PHOTO_URI, null)?.let { uriStr ->
            lifecycleScope.launch {
                try {
                    val uri = Uri.parse(uriStr)
                    val bmp = loadBitmapFromUri(uri)
                    bmp?.let { ivProfile.setImageBitmap(it) }
                } catch (e: Exception) {
                    Log.w(TAG, "Could not load saved profile uri", e)
                }
            }
        }

        val dark = prefs.getBoolean(KEY_THEME_DARK, false)
        switchTheme.isChecked = dark
        applyTheme(dark)

        var switchIgnore = true
        switchTheme.setOnCheckedChangeListener { _, isChecked ->
            if (switchIgnore) {
                switchIgnore = false
                return@setOnCheckedChangeListener
            }
            prefs.edit().putBoolean(KEY_THEME_DARK, isChecked).apply()
            applyTheme(isChecked)
            activity?.recreate()
        }

        val languages = listOf(getString(R.string.language_ru), getString(R.string.language_en), getString(R.string.language_ar))
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, languages)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerLang.adapter = adapter

        val savedLang = prefs.getString(KEY_LANGUAGE, "ru") ?: "ru"
        val selPos = when (savedLang) { "ru" -> 0; "en" -> 1; "ar" -> 2; else -> 0 }

        var ignoreInitialSelection = true
        spinnerLang.setSelection(selPos)
        spinnerLang.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                if (ignoreInitialSelection) {
                    ignoreInitialSelection = false
                    return
                }
                val langCode = when (position) { 0 -> "ru"; 1 -> "en"; 2 -> "ar"; else -> "ru" }
                prefs.edit().putString(KEY_LANGUAGE, langCode).apply()
                try {
                    LocaleHelper.setLocale(requireContext(), langCode)
                    activity?.recreate()
                } catch (e: Exception) {
                    Log.w(TAG, "Locale change failed", e)
                    Toast.makeText(requireContext(), getString(R.string.toast_locale_error), Toast.LENGTH_SHORT).show()
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>) {}
        }

        btnSaveProfile.setOnClickListener {
            prefs.edit()
                .putString(KEY_PROFILE_NAME, etUsername.text.toString().trim())
                .putString(KEY_PROFILE_PHONE, etPhone.text.toString().trim())
                .apply()
            Toast.makeText(requireContext(), getString(R.string.profile_saved), Toast.LENGTH_SHORT).show()
        }

        btnChangePhoto.setOnClickListener { pickImage.launch("image/*") }

        btnLogout.setOnClickListener {
            prefs.edit().putBoolean(KEY_LOGGED_IN, false).apply()
            startActivity(Intent(requireContext(), AuthActivity::class.java))
            activity?.finish()
        }

        btnDelete.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle(getString(R.string.delete_confirm))
                .setMessage(getString(R.string.delete_confirm_message))
                .setPositiveButton(getString(R.string.yes)) { _, _ ->
                    lifecycleScope.launch {
                        try {
                            withContext(Dispatchers.IO) {
                                val db = DbHelper(requireContext())
                                db.deleteAllUsers()
                                db.close()
                            }
                        } catch (e: Exception) {
                            Log.e(TAG, "deleteAllUsers failed", e)
                        }
                        prefs.edit().clear().apply()
                        startActivity(Intent(requireContext(), AuthActivity::class.java))
                        activity?.finish()
                    }
                }
                .setNegativeButton(getString(R.string.no), null)
                .show()
        }
    }

    private suspend fun loadBitmapFromUri(uri: Uri): Bitmap? = withContext(Dispatchers.IO) {
        try {
            requireContext().contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream)
            }
        } catch (e: IOException) {
            Log.e(TAG, "Error decoding bitmap from uri", e)
            null
        } catch (e: Exception) {
            Log.e(TAG, "Unexpected error loading bitmap", e)
            null
        }
    }

    private fun applyTheme(dark: Boolean) {
        AppCompatDelegate.setDefaultNightMode(
            if (dark) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
        )
    }
}
