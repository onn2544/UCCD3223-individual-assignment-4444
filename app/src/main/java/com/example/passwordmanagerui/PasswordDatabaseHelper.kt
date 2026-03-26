package com.example.passwordmanagerui

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class PasswordDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, "passwords.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE passwords (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                site TEXT NOT NULL,
                username TEXT NOT NULL,
                password TEXT NOT NULL,
                extra_pin TEXT,
                question TEXT,
                answer TEXT
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS passwords")
        onCreate(db)
    }

    fun insertPassword(
        site: String,
        username: String,
        password: String,
        extraPin: String?,
        question: String?,
        answer: String?
    ) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("site", site)
            put("username", username)
            put("password", password)
            put("extra_pin", extraPin)
            put("question", question)
            put("answer", answer)
        }
        db.insert("passwords", null, values)
    }

    fun updatePassword(
        id: Long,
        site: String,
        username: String,
        password: String,
        extraPin: String?,
        question: String?,
        answer: String?
    ) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("site", site)
            put("username", username)
            put("password", password)
            put("extra_pin", extraPin)
            put("question", question)
            put("answer", answer)
        }
        db.update("passwords", values, "id = ?", arrayOf(id.toString()))
    }

    fun deletePassword(id: Long) {
        val db = writableDatabase
        db.delete("passwords", "id = ?", arrayOf(id.toString()))
    }

    fun getAllPasswords(): List<PasswordEntry> {
        val db = readableDatabase
        val list = mutableListOf<PasswordEntry>()

        val cursor = db.rawQuery("SELECT * FROM passwords ORDER BY id DESC", null)
        cursor.use {
            if (it.moveToFirst()) {
                do {
                    val id = it.getLong(it.getColumnIndexOrThrow("id"))
                    val site = it.getString(it.getColumnIndexOrThrow("site"))
                    val username = it.getString(it.getColumnIndexOrThrow("username"))
                    val password = it.getString(it.getColumnIndexOrThrow("password"))
                    val extraPin = it.getString(it.getColumnIndexOrThrow("extra_pin"))
                    val question = it.getString(it.getColumnIndexOrThrow("question"))
                    val answer = it.getString(it.getColumnIndexOrThrow("answer"))

                    list.add(
                        PasswordEntry(
                            id = id,
                            site = site,
                            username = username,
                            password = password,
                            extraPin = extraPin,
                            question = question,
                            answer = answer
                        )
                    )
                } while (it.moveToNext())
            }
        }

        return list
    }
}