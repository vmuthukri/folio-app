package com.foliox.app

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class FamilyMember(
    val id: String,
    var name: String,
    var relation: String,
    var status: String = "Active",
    var brokerAccountId: String? = null,
    var broker: String? = null,
    var nickname: String? = null,
    var apiKey: String? = null,
    var apiSecret: String? = null,
    var isAuthenticated: Boolean = false,
    var requestToken: String? = null,
    var accessToken: String? = null,
    var brokerStatus: String? = null
) : Parcelable
