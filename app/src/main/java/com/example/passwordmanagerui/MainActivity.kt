package com.example.passwordmanagerui

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var fabAdd: FloatingActionButton
    private lateinit var dbHelper: PasswordDatabaseHelper
    private lateinit var adapter: PasswordAdapter
    private val items = mutableListOf<PasswordEntry>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        dbHelper = PasswordDatabaseHelper(this)

        recyclerView = findViewById(R.id.rvPasswords)
        fabAdd = findViewById(R.id.fabAdd)

        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = PasswordAdapter(
            items,
            onToggleDetails = { position -> toggleDetails(position) },
            onCopyPassword = { position -> copyPassword(position) },
            onEditPassword = { position -> editPassword(position) }
        )
        recyclerView.adapter = adapter

        loadData()

        fabAdd.setOnClickListener {
            showPasswordDialog()
        }
    }

    private fun loadData() {
        items.clear()
        items.addAll(dbHelper.getAllPasswords())
        adapter.notifyDataSetChanged()

        val tvEmpty = findViewById<TextView>(R.id.tvEmpty)
        if (items.isEmpty()) {
            recyclerView.visibility = View.GONE
            tvEmpty.visibility = View.VISIBLE
        } else {
            recyclerView.visibility = View.VISIBLE
            tvEmpty.visibility = View.GONE
        }
    }

    private fun toggleDetails(position: Int) {
        if (position == RecyclerView.NO_POSITION) return
        val item = items[position]
        item.showDetails = !item.showDetails
        adapter.notifyItemChanged(position)
    }

    private fun copyPassword(position: Int) {
        if (position == RecyclerView.NO_POSITION) return
        val item = items[position]
        val clipboard = getSystemService(CLIPBOARD_SERVICE) as android.content.ClipboardManager
        val clip = android.content.ClipData.newPlainText("password", item.password)
        clipboard.setPrimaryClip(clip)
        android.widget.Toast.makeText(this, "Password copied", android.widget.Toast.LENGTH_SHORT)
            .show()
    }

    private fun editPassword(position: Int) {
        if (position == RecyclerView.NO_POSITION) return
        val item = items[position]
        showPasswordDialog(existing = item)
    }

    private fun showPasswordDialog(existing: PasswordEntry? = null) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_password, null)

        val etSite = dialogView.findViewById<android.widget.EditText>(R.id.etSite)
        val etUsername = dialogView.findViewById<android.widget.EditText>(R.id.etUsername)
        val etPassword = dialogView.findViewById<android.widget.EditText>(R.id.etPassword)
        val etExtraPin = dialogView.findViewById<android.widget.EditText>(R.id.etExtraPin)
        val etQuestion = dialogView.findViewById<android.widget.EditText>(R.id.etQuestion)
        val etAnswer = dialogView.findViewById<android.widget.EditText>(R.id.etAnswer)
        val tvError = dialogView.findViewById<android.widget.TextView>(R.id.tvDialogError)

        if (existing != null) {
            etSite.setText(existing.site)
            etUsername.setText(existing.username)
            etPassword.setText(existing.password)
            etExtraPin.setText(existing.extraPin ?: "")
            etQuestion.setText(existing.question ?: "")
            etAnswer.setText(existing.answer ?: "")
        }

        AlertDialog.Builder(this)
            .setTitle(if (existing == null) "Add Password" else "Edit Password")
            .setView(dialogView)
            .setPositiveButton("Save", null)
            .setNegativeButton("Cancel", null)
            .apply {
                if (existing != null) {
                    setNeutralButton("Delete", null)
                }
            }
            .create()
            .also { dialog ->
                dialog.setOnShowListener {
                    val btnSave = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    val btnDelete =
                        if (existing != null) dialog.getButton(AlertDialog.BUTTON_NEUTRAL) else null

                    btnSave.setOnClickListener {
                        val site = etSite.text.toString().trim()
                        val username = etUsername.text.toString().trim()
                        val password = etPassword.text.toString().trim()
                        val extraPin = etExtraPin.text.toString().trim().ifEmpty { null }
                        val question = etQuestion.text.toString().trim().ifEmpty { null }
                        val answer = etAnswer.text.toString().trim().ifEmpty { null }

                        if (site.isEmpty() || username.isEmpty() || password.isEmpty()) {
                            tvError.text = "Site, Username and Password are required"
                            tvError.visibility = View.VISIBLE
                            return@setOnClickListener
                        }

                        if (!question.isNullOrEmpty() && answer.isNullOrEmpty()) {
                            tvError.text = "Answer is required when question is filled"
                            tvError.visibility = View.VISIBLE
                            return@setOnClickListener
                        }

                        if (existing == null) {
                            dbHelper.insertPassword(
                                site,
                                username,
                                password,
                                extraPin,
                                question,
                                answer
                            )
                        } else {
                            dbHelper.updatePassword(
                                existing.id,
                                site,
                                username,
                                password,
                                extraPin,
                                question,
                                answer
                            )
                        }

                        loadData()
                        dialog.dismiss()
                    }

                    btnDelete?.setOnClickListener {
                        AlertDialog.Builder(this)
                            .setTitle("Delete password")
                            .setMessage("Are you sure you want to delete \"${existing?.site}\"?")
                            .setPositiveButton("Delete") { _, _ ->
                                if (existing != null) {
                                    dbHelper.deletePassword(existing.id)
                                    loadData()
                                }
                                dialog.dismiss()
                            }
                            .setNegativeButton("Cancel", null)
                            .show()
                    }
                }
                dialog.show()
            }
    }
}