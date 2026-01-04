package com.foliox.app.ui.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.foliox.app.data.local.BrokerType
import com.foliox.app.data.local.FamilyMemberEntity
import com.foliox.app.FamilyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: FamilyViewModel) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Family Management") },
                actions = {
                    IconButton(onClick = {
                        // Add a blank member to DB immediately to start editing
                        viewModel.saveMember(FamilyMemberEntity(name = "", relation = "Self"))
                    }) {
                        Icon(Icons.Default.Add, "Add Member")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(Color(0xFFF5F7FA)),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(16.dp)
        ) {
            items(state.members, key = { it.id }) { member ->
                val isEditing = state.isMemberInEditMode(member)
                if (isEditing) {
                    EditMemberCard(
                        member = member,
                        onSave = { updated -> viewModel.saveMember(updated) },
                        onCancel = { viewModel.cancelEditing() },
                        onAuth = { viewModel.launchAuthFlow(context, it) }
                    )
                } else {
                    ViewMemberCard(
                        member = member,
                        onEdit = { viewModel.startEditing(member.id) },
                        onDelete = { viewModel.deleteMember(member) },
                        onReAuth = { viewModel.launchAuthFlow(context, member) }
                    )
                }
            }
        }
    }
}

// --- View Mode Card ---
@Composable
fun ViewMemberCard(
    member: FamilyMemberEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onReAuth: () -> Unit
) {
    Card(elevation = CardDefaults.cardElevation(2.dp)) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = member.name.ifEmpty { "New Member" }, style = MaterialTheme.typography.titleMedium)

                Row(verticalAlignment = Alignment.CenterVertically) {
                    SuggestionChip(onClick = {}, label = { Text(member.relation) })
                    Spacer(modifier = Modifier.width(8.dp))
                    if (member.broker != BrokerType.NONE) {
                        AssistChip(
                            onClick = {},
                            label = { Text(member.broker.name) },
                            colors = AssistChipDefaults.assistChipColors(leadingIconContentColor = Color.Blue)
                        )
                    }
                }
            }

            // Status Icon
            if (member.isConnected) {
                Icon(Icons.Default.CheckCircle, "Connected", tint = Color(0xFF52C41A))
            } else if (member.broker != BrokerType.NONE) {
                IconButton(onClick = onReAuth) {
                    Icon(Icons.Default.Lock, "Auth Required", tint = Color.Red)
                }
            }

            // Actions
            IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, "Edit") }
            IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, "Delete", tint = Color.Gray) }
        }
    }
}

// --- Edit Mode Card ---
 @Composable
fun EditMemberCard(
    member: FamilyMemberEntity,
    onSave: (FamilyMemberEntity) -> Unit,
    onCancel: () -> Unit,
    onAuth: (FamilyMemberEntity) -> Unit
) {
    var name by remember { mutableStateOf(member.name) }
    var relation by remember { mutableStateOf(member.relation) }
    var broker by remember { mutableStateOf(member.broker) }
    var nickname by remember { mutableStateOf(member.nickname ?: "") }
    var apiKey by remember { mutableStateOf(member.apiKey ?: "") }
    var apiSecret by remember { mutableStateOf(member.apiSecret ?: "") }
    // 1. New State for Request Token
    var requestToken by remember { mutableStateOf(member.requestToken ?: "") }

    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Edit Member", fontWeight = FontWeight.Bold)

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Name") },
                modifier = Modifier.fillMaxWidth()
            )

            // Relation Chips
            Row {
                listOf("Self", "Spouse", "Child").forEach { rel ->
                    FilterChip(
                        selected = relation == rel,
                        onClick = { relation = rel },
                        label = { Text(rel) },
                        modifier = Modifier.padding(end = 4.dp)
                    )
                }
            }

            // Broker Config
            Text("Broker Connection", style = MaterialTheme.typography.labelLarge)
            Row {
                BrokerType.values().forEach { b ->
                    if (b != BrokerType.NONE) {
                        FilterChip(
                            selected = broker == b,
                            onClick = { broker = b },
                            label = { Text(b.name) },
                            modifier = Modifier.padding(end = 4.dp)
                        )
                    }
                }
            }

            if (broker != BrokerType.NONE) {
                OutlinedTextField(
                    value = nickname,
                    onValueChange = { nickname = it },
                    label = { Text("User ID / Nickname") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = apiKey,
                    onValueChange = { apiKey = it },
                    label = { Text("API Key") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = apiSecret,
                    onValueChange = { apiSecret = it },
                    label = { Text("API Secret") },
                    modifier = Modifier.fillMaxWidth()
                )

                // 2. New Input Field for Request Token
                OutlinedTextField(
                    value = requestToken,
                    onValueChange = { requestToken = it },
                    label = { Text("Request Token (Optional / Manual)") },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Paste token manually if auth fails") }
                )

                Button(
                    onClick = {
                        val updatedMember = member.copy(
                            name = name,
                            relation = relation,
                            broker = broker,
                            apiKey = apiKey,
                            apiSecret = apiSecret,
                            nickname = nickname
                        )
                        updatedMember.requestToken = requestToken
                        onAuth(updatedMember)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFAAD14)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.AccountBox, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Authenticate")
                }
            }

            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                TextButton(onClick = onCancel) { Text("Cancel") }
                Spacer(Modifier.width(8.dp))
                Button(onClick = {
                    val updatedMember = member.copy(
                        name = name,
                        relation = relation,
                        broker = broker,
                        apiKey = apiKey,
                        apiSecret = apiSecret,
                        nickname = nickname
                    )
                    updatedMember.requestToken = requestToken
                    onSave(updatedMember)
                }) {
                    Text("Save")
                }
            }
        }
    }
}