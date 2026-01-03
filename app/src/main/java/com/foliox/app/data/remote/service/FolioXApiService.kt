package com.foliox.app.data.remote.service

import com.foliox.app.data.remote.BrokerConnectRequest
import com.foliox.app.data.remote.BrokerConnectResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface FolioXApiService {
    @POST("public/api/v1/brokers/connect")
    suspend fun connectBroker(@Body request: BrokerConnectRequest): Response<BrokerConnectResponse>
}