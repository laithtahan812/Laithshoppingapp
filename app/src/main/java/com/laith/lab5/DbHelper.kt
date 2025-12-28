package com.laith.lab5

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Log

class DbHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "app.db"
        private const val DATABASE_VERSION = 1

        const val TABLE_USERS = "users"
        const val COL_ID = "id"
        const val COL_LOGIN = "login"
        const val COL_EMAIL = "email"
        const val COL_PASSWORD = "password"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val query = """
            CREATE TABLE $TABLE_USERS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_LOGIN TEXT NOT NULL,
                $COL_EMAIL TEXT NOT NULL,
                $COL_PASSWORD TEXT NOT NULL
            )
        """.trimIndent()
        db.execSQL(query)
        Log.d("DB_DEBUG", "Users table created")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        onCreate(db)
    }

    // Добавление пользователя
    fun addUser(user: User): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_LOGIN, user.login)
            put(COL_EMAIL, user.email)
            put(COL_PASSWORD, user.password)
        }
        val id = db.insert(TABLE_USERS, null, values)
        db.close()
        Log.d("DB_DEBUG", "User added: ${user.login} id=$id")
        return id
    }

    /**
     * Возвращает объект User, если логин+пароль совпали; иначе null.
     */
    fun getUser(login: String, password: String): User? {
        val db = readableDatabase
        val query = "SELECT * FROM $TABLE_USERS WHERE $COL_LOGIN = ? AND $COL_PASSWORD = ?"
        val cursor = db.rawQuery(query, arrayOf(login, password))
        var user: User? = null
        if (cursor.moveToFirst()) {
            val id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID))
            val l = cursor.getString(cursor.getColumnIndexOrThrow(COL_LOGIN))
            val e = cursor.getString(cursor.getColumnIndexOrThrow(COL_EMAIL))
            val p = cursor.getString(cursor.getColumnIndexOrThrow(COL_PASSWORD))
            // User data class below: id is nullable Int?
            user = User(id = id, login = l, email = e, password = p)
        }
        cursor.close()
        db.close()
        return user
    }

    /**
     * Удалить всех пользователей — безопасно вызывать из "delete account"
     */
    fun deleteAllUsers() {
        try {
            val db = writableDatabase
            db.delete(TABLE_USERS, null, null)
            db.close()
            Log.d("DB_DEBUG", "All users deleted")
        } catch (ex: Exception) {
            Log.e("DB_DEBUG", "deleteAllUsers failed: ${ex.message}")
        }
    }
}
