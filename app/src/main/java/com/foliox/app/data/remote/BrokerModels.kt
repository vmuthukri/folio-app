package com.foliox.app.data.remote


import com.google.gson.annotations.SerializedName

// What we send to the API
data class BrokerConnectRequest(
    @SerializedName("clientId") val clientId: String?, // Maps to nickname
    @SerializedName("apiKey") val apiKey: String?,
    @SerializedName("apiSecret") val apiSecret: String?,
    @SerializedName("brokerType") val brokerType: String,
    @SerializedName("otherData") val otherData: Map<String, Any> // Contains requestToken
)

// What we get back from the API
data class BrokerConnectResponse(
    @SerializedName("status") val status: String,
    @SerializedName("otherData") val otherData: Map<String, Any>?,
    @SerializedName("message") val message: String?
)