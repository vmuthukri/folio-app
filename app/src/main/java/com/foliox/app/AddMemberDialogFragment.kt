package com.foliox.app

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import androidx.fragment.app.DialogFragment

class AddMemberDialogFragment : DialogFragment() {

    interface AddMemberDialogListener {
        fun onSave(originalMember: FamilyMember?, newName: String, newRelation: String)
        fun onDelete(member: FamilyMember)
    }

    private var member: FamilyMember? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        member = arguments?.getParcelable("member")
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.dialog_add_member, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val nameEditText = view.findViewById<EditText>(R.id.name_edit_text)
        val relationEditText = view.findViewById<EditText>(R.id.relation_edit_text)
        val saveButton = view.findViewById<Button>(R.id.save_button)
        val cancelButton = view.findViewById<Button>(R.id.cancel_button)
        val deleteButton = view.findViewById<Button>(R.id.delete_button)

        member?.let {
            nameEditText.setText(it.name)
            relationEditText.setText(it.relation)
        }

        val listener = targetFragment as? AddMemberDialogListener

        saveButton.setOnClickListener {
            listener?.onSave(member, nameEditText.text.toString(), relationEditText.text.toString())
            dismiss()
        }

        cancelButton.setOnClickListener {
            dismiss()
        }

        deleteButton.setOnClickListener {
            member?.let { listener?.onDelete(it) }
            dismiss()
        }

        deleteButton.visibility = if (member == null) View.GONE else View.VISIBLE
    }

    companion object {
        fun newInstance(member: FamilyMember?): AddMemberDialogFragment {
            val args = Bundle()
            args.putParcelable("member", member)
            val fragment = AddMemberDialogFragment()
            fragment.arguments = args
            return fragment
        }
    }
}
