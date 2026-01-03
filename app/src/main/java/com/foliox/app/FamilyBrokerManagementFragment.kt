package com.foliox.app

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.util.UUID

class FamilyBrokerManagementFragment : Fragment(), AddMemberDialogFragment.AddMemberDialogListener, FamilyMemberAdapter.OnEditClickListener {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: FamilyMemberAdapter
    private val familyMembers = mutableListOf<FamilyMember>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_family_broker_management, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.recycler_view)
        recyclerView.layoutManager = LinearLayoutManager(context)

        // Create sample data
        familyMembers.add(FamilyMember(id = "1", name = "Venkat", relation = "Self", broker = "KITE"))
        familyMembers.add(FamilyMember(id = "2", name = "Preethi", relation = "Spouse", broker = "UPSTOX"))

        adapter = FamilyMemberAdapter(familyMembers, this)
        recyclerView.adapter = adapter

        val fab = view.findViewById<View>(R.id.fab_add_member)
        fab.setOnClickListener {
            val addMemberDialog = AddMemberDialogFragment.newInstance(null)
            addMemberDialog.setTargetFragment(this, 0)
            addMemberDialog.show(parentFragmentManager, "AddMemberDialogFragment")
        }
    }

    override fun onSave(originalMember: FamilyMember?, newName: String, newRelation: String) {
        if (originalMember == null) {
            // Add new member
            val newMember = FamilyMember(id = UUID.randomUUID().toString(), name = newName, relation = newRelation)
            familyMembers.add(newMember)
            adapter.notifyItemInserted(familyMembers.size - 1)
        } else {
            // Update existing member
            val index = familyMembers.indexOf(originalMember)
            if (index != -1) {
                val updatedMember = originalMember.copy(name = newName, relation = newRelation)
                familyMembers[index] = updatedMember
                adapter.notifyItemChanged(index)
            }
        }
    }

    override fun onDelete(member: FamilyMember) {
        val index = familyMembers.indexOf(member)
        if (index != -1) {
            familyMembers.removeAt(index)
            adapter.notifyItemRemoved(index)
        }
    }

    override fun onEditClick(member: FamilyMember) {
        val addMemberDialog = AddMemberDialogFragment.newInstance(member)
        addMemberDialog.setTargetFragment(this, 0)
        addMemberDialog.show(parentFragmentManager, "AddMemberDialogFragment")
    }
}
