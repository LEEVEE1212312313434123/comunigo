package com.example.comunigo.ui.contacts

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.comunigo.data.model.FriendResponse
import com.example.comunigo3.R
import com.google.android.material.switchmaterial.SwitchMaterial

class ContactAdapter(
    private var contacts: List<FriendResponse>,
    private val onStatusChanged: (Int, Boolean, Boolean) -> Unit,
    private val onDeleteClicked: (Int) -> Unit,
    private val onViewClicked: (FriendResponse) -> Unit
) : RecyclerView.Adapter<ContactAdapter.ContactViewHolder>() {

    fun updateData(newContacts: List<FriendResponse>) {
        contacts = newContacts
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ContactViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_contact, parent, false)
        return ContactViewHolder(view)
    }

    override fun onBindViewHolder(holder: ContactViewHolder, position: Int) {
        val contact = contacts[position]
        holder.bind(contact)
    }

    override fun getItemCount(): Int = contacts.size

    inner class ContactViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvName: TextView = itemView.findViewById(R.id.tvContactName)
        private val tvPhone: TextView = itemView.findViewById(R.id.tvContactPhone)
        private val switchFavorite: SwitchMaterial = itemView.findViewById(R.id.switchFavorite)
        private val switchSos: SwitchMaterial = itemView.findViewById(R.id.switchSos)
        private val btnDelete: View = itemView.findViewById(R.id.btnDeleteContact)
        private val btnView: View = itemView.findViewById(R.id.btnViewContact)

        fun bind(contact: FriendResponse) {
            tvName.text = contact.aliasName.ifEmpty { "Amigo" }
            tvPhone.text = contact.phone

            // Remove listeners before setting checked state to avoid triggering them
            switchFavorite.setOnCheckedChangeListener(null)
            switchSos.setOnCheckedChangeListener(null)

            switchFavorite.isChecked = contact.isFavorite
            switchSos.isChecked = contact.isSosContact

            switchFavorite.setOnCheckedChangeListener { _, isChecked ->
                onStatusChanged(contact.id, isChecked, switchSos.isChecked)
            }
            switchSos.setOnCheckedChangeListener { _, isChecked ->
                onStatusChanged(contact.id, switchFavorite.isChecked, isChecked)
            }
            
            btnDelete.setOnClickListener {
                onDeleteClicked(contact.id)
            }
            
            btnView.setOnClickListener {
                onViewClicked(contact)
            }
        }
    }
}
