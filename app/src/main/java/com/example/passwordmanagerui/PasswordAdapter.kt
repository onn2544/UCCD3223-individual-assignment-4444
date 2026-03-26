package com.example.passwordmanagerui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class PasswordAdapter(
    private val items: List<PasswordEntry>,
    private val onToggleDetails: (Int) -> Unit,
    private val onCopyPassword: (Int) -> Unit,
    private val onEditPassword: (Int) -> Unit
) : RecyclerView.Adapter<PasswordAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvSite: TextView = view.findViewById(R.id.tvSite)
        val tvUsername: TextView = view.findViewById(R.id.tvUsername)
        val tvPassword: TextView = view.findViewById(R.id.tvPassword)
        val btnShowHide: Button = view.findViewById(R.id.btnShowHide)
        val btnCopy: Button = view.findViewById(R.id.btnCopy)
        val btnEdit: Button = view.findViewById(R.id.btnEdit)
        val tvExtraPin: TextView = view.findViewById(R.id.tvExtraPin)
        val tvQuestion: TextView = view.findViewById(R.id.tvQuestion)
        val tvAnswer: TextView = view.findViewById(R.id.tvAnswer)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_password, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]

        holder.tvSite.text = item.site
        holder.tvUsername.text = "Username: ${item.username}"
        holder.tvPassword.text =
            if (item.showDetails) "Password: ${item.password}" else "Password: ********"

        if (item.showDetails) {
            // Optional fields
            if (!item.extraPin.isNullOrEmpty()) {
                holder.tvExtraPin.visibility = View.VISIBLE
                holder.tvExtraPin.text = "Extra PIN: ${item.extraPin}"
            } else {
                holder.tvExtraPin.visibility = View.GONE
            }

            if (!item.question.isNullOrEmpty()) {
                holder.tvQuestion.visibility = View.VISIBLE
                holder.tvQuestion.text = "Question: ${item.question}"
            } else {
                holder.tvQuestion.visibility = View.GONE
            }

            if (!item.answer.isNullOrEmpty()) {
                holder.tvAnswer.visibility = View.VISIBLE
                holder.tvAnswer.text = "Answer: ${item.answer}"
            } else {
                holder.tvAnswer.visibility = View.GONE
            }

            holder.btnShowHide.text = "Hide"
            holder.btnCopy.visibility = View.VISIBLE   // show Copy only when revealed
        } else {
            holder.tvExtraPin.visibility = View.GONE
            holder.tvQuestion.visibility = View.GONE
            holder.tvAnswer.visibility = View.GONE

            holder.btnShowHide.text = "Show"
            holder.btnCopy.visibility = View.GONE      // hide Copy when masked
        }

        holder.btnShowHide.setOnClickListener {
            onToggleDetails(holder.adapterPosition)
        }

        holder.btnCopy.setOnClickListener {
            onCopyPassword(holder.adapterPosition)
        }

        holder.btnEdit.setOnClickListener {
            onEditPassword(holder.adapterPosition)
        }
    }
}