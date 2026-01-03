package com.foliox.app.data.local

import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey
import java.util.UUID

enum class BrokerType { KITE, UPSTOX, PAYTM, SKY, NONE }

@Entity(tableName = "family_members")
data class FamilyMemberEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String,
    val relation: String, // Self, Spouse, etc.
    val status: String = "Active",

    // Broker Details (Embedded directly for simplicity, or use a separate table)
    val broker: BrokerType = BrokerType.NONE,
    val nickname: String? = null,
    val apiKey: String? = null,
    val apiSecret: String? = null,
    val tokenDate: Long? = null, // To check expiry

    // This stores the response from server (access_token, etc.)
    // Make sure your AppDatabase class has @TypeConverters(Converters::class)
    val otherData: Map<String, Any>? = null,

    val isConnected: Boolean = false
) {
    // This field is NOT saved to DB, only used in the UI to pass the token
    @Ignore
    var requestToken: String? = null
}