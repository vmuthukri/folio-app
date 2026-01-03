package com.foliox.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.foliox.app.ui.theme.FolioXTheme
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FamilyBrokerManagementScreen() {
    val familyMembers = remember {
        mutableStateListOf(
            FamilyMember(id = "1", name = "Venkat", relation = "Self", broker = "KITE"),
            FamilyMember(id = "2", name = "Preethi", relation = "Spouse", broker = "UPSTOX")
        )
    }
    var showDialog by remember { mutableStateOf(false) }
    var memberToEdit by remember { mutableStateOf<FamilyMember?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Family & Broker Management") }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }) {
                Icon(Icons.Filled.Add, contentDescription = "Add Family Member")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(familyMembers) { member ->
                FamilyMemberItem(member = member) {
                    memberToEdit = it
                    showDialog = true
                }
            }
        }
    }

    if (showDialog) {
        AddEditMemberDialog(
            member = memberToEdit,
            onDismiss = { showDialog = false; memberToEdit = null },
            onSave = {
                if (memberToEdit == null) {
                    familyMembers.add(it)
                } else {
                    val index = familyMembers.indexOfFirst { m -> m.id == it.id }
                    if (index != -1) {
                        familyMembers[index] = it
                    }
                }
                showDialog = false
                memberToEdit = null
            },
            onDelete = {
                familyMembers.remove(it)
                showDialog = false
                memberToEdit = null
            }
        )
    }
}

@Composable
fun FamilyMemberItem(member: FamilyMember, onEditClick: (FamilyMember) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(text = member.name, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "Relation: ${member.relation}", style = MaterialTheme.typography.bodySmall)
                Text(text = "Broker: ${member.broker ?: "N/A"}", style = MaterialTheme.typography.bodySmall)
            }
            IconButton(onClick = { onEditClick(member) }) {
                Icon(Icons.Filled.Edit, contentDescription = "Edit Member")
            }
        }
    }
}

@Composable
fun AddEditMemberDialog(
    member: FamilyMember?,
    onDismiss: () -> Unit,
    onSave: (FamilyMember) -> Unit,
    onDelete: (FamilyMember) -> Unit,
) {
    var name by remember(member) { mutableStateOf(member?.name ?: "") }
    var relation by remember(member) { mutableStateOf(member?.relation ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (member == null) "Add Member" else "Edit Member") },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") }
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = relation,
                    onValueChange = { relation = it },
                    label = { Text("Relation") }
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                val savedMember = member?.copy(name = name, relation = relation) ?: FamilyMember(
                    id = UUID.randomUUID().toString(),
                    name = name,
                    relation = relation
                )
                onSave(savedMember)
            }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
        modifier = Modifier.padding(16.dp)
    )
}


@Preview(showBackground = true)
@Composable
fun FamilyBrokerManagementScreenPreview() {
    FolioXTheme {
        FamilyBrokerManagementScreen()
    }
}
