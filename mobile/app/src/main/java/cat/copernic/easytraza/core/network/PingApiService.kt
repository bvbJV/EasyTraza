package cat.copernic.easytraza.core.network

import retrofit2.Response
import retrofit2.http.GET

interface PingApiService {
    @GET("ping")
    suspend fun ping(): Response<Map<String, String>>
}