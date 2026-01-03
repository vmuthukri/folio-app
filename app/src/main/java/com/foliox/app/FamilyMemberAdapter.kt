package com.foliox.app

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class FamilyMemberAdapter(
    private val familyMembers: MutableList<FamilyMember>,
    private val listener: OnEditClickListener
) : RecyclerView.Adapter<FamilyMemberAdapter.ViewHolder>() {

    interface OnEditClickListener {
        fun onEditClick(member: FamilyMember)
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val nameTextView: TextView = view.findViewById(R.id.name)
        val relationTextView: TextView = view.findViewById(R.id.relation)
        val brokerTextView: TextView = view.findViewById(R.id.broker)
        val editButton: ImageButton = view.findViewById(R.id.edit_button)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_family_member, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val member = familyMembers[position]
        holder.nameTextView.text = member.name
        holder.relationTextView.text = member.relation
        holder.brokerTextView.text = member.broker ?: "No Broker"
        holder.editButton.setOnClickListener {
            listener.onEditClick(member)
        }
    }

    override fun getItemCount() = familyMembers.size
}
