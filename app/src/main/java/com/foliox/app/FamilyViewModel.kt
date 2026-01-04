package com.foliox.app

import android.content.Context
import android.net.Uri
import androidx.browser.customtabs.CustomTabsIntent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.foliox.app.data.local.BrokerType
import com.foliox.app.data.local.FamilyDao
import com.foliox.app.data.local.FamilyMemberEntity
import com.foliox.app.data.remote.BrokerConnectRequest
import com.foliox.app.data.remote.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.util.Log

// UI State Definition
data class SettingsUiState(
    val members: List<FamilyMemberEntity> = emptyList(),
    val isLoading: Boolean = false,
    val editModeId: String? = null // Changed to String to match Room Entity ID
){
    /**
     * Encapsulated logic to check if a specific member is being edited.
     * This makes the check reusable and the logic is co-located with the data it operates on.
     */
    fun isMemberInEditMode(member: FamilyMemberEntity): Boolean {
        return editModeId == member.id
    }
}

class FamilyViewModel(private val dao: FamilyDao) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        // Automatically load members when ViewModel starts
        viewModelScope.launch {
            dao.getAllMembers().collect { list ->
                _uiState.update { it.copy(members = list) }
            }
        }
    }

    // --- Actions ---

    fun startEditing(id: String) {
        _uiState.update { it.copy(editModeId = id) }
    }

    fun cancelEditing() {
        _uiState.update { it.copy(editModeId = null) }
    }

    // THIS IS THE MAIN LOGIC FOR API INTEGRATION
    fun saveMember(member: FamilyMemberEntity) {
        viewModelScope.launch(Dispatchers.IO) { // Run on Background Thread

            // We create a mutable copy so we can modify it if the API succeeds
            var memberToSave = member

            try {
                // 1. Check if we have a Broker and a fresh Request Token
                if (member.broker != BrokerType.NONE && !member.requestToken.isNullOrBlank()) {

                    // 2. Prepare the Request JSON
                    val requestPayload = BrokerConnectRequest(
                        clientId = member.nickname,
                        apiKey = member.apiKey,
                        apiSecret = member.apiSecret,
                        brokerType = member.broker.name, // e.g., "KITE"
                        otherData = mapOf("requestToken" to member.requestToken!!)
                    )

                    // 3. Call the API
                    val response = RetrofitClient.apiService.connectBroker(requestPayload)

                    // 4. Handle Success
                    if (response.isSuccessful && response.body()?.status == "CONNECTED") {
                        val serverData = response.body()?.otherData ?: emptyMap()

                        // Merge new server data (access_token) with any existing data
                        val newOtherData = (member.otherData?.toMutableMap() ?: mutableMapOf()).apply {
                            putAll(serverData)
                        }

                        // Update the member object
                        memberToSave = member.copy(
                            otherData = newOtherData,
                            isConnected = true
                        )
                        // Clear requestToken so we don't try to use it again (it's one-time use)
                        memberToSave.requestToken = null

                    } else {
                        // Optional: Handle API failure (log it or set error state)
                        println("API Error: ${response.errorBody()?.string()}")
                    }
                }
                Log.i("FamilyViewModel", "Saving member: ${member.name}")

                // 5. Save to Local Database (Room)
                dao.insertMember(memberToSave)

                // 6. Reset UI on Main Thread
                withContext(Dispatchers.Main) {
                    _uiState.update { it.copy(editModeId = null) }
                }

            } catch (e: Exception) {
                e.printStackTrace()
                // Ideally, show an error message to the user here
            }
        }
    }

    fun deleteMember(member: FamilyMemberEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteMember(member)
        }
    }

    // --- Auth Logic (Chrome Custom Tabs) ---
    fun launchAuthFlow(context: Context, member: FamilyMemberEntity) {
        // Construct the URL based on the broker
        val url = when (member.broker) {
            BrokerType.KITE -> "https://kite.trade/connect/login?v=3&api_key=${member.apiKey}"
            BrokerType.UPSTOX -> "https://api.upstox.com/v2/login/authorization/dialog?client_id=${member.apiKey}&redirect_uri=YOUR_REDIRECT_URI_HERE"
            else -> return
        }

        // Launch the Browser
        val customTabsIntent = CustomTabsIntent.Builder().build()
        customTabsIntent.launchUrl(context, Uri.parse(url))
    }

    // This is called if you use Deep Linking (Browser redirects back to App)
    // For now, it just updates the DB with the token so the UI sees it.
    // The user will then click "Save" to trigger the API call above.
    fun handleAuthCallback(memberId: String, requestToken: String) {
        viewModelScope.launch(Dispatchers.IO) {
            // Find member, attach token, and update DB temporarily
            // This allows the "Edit" screen to pre-fill the token field
            val member = dao.getMemberById(memberId) // You might need to add this query to DAO
            if (member != null) {
                // We don't save to DB here to avoid triggering logic,
                // or we save strictly the token so the UI picks it up.
                // For simplicity, we assume the UI handles the paste or deep link state.
                member.requestToken = requestToken
                dao.insertMember(member)
            }
        }
    }
}