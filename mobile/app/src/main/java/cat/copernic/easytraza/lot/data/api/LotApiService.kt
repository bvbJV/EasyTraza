package cat.copernic.easytraza.lot.data.api

import cat.copernic.easytraza.lot.model.LotDto
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/** Interfície Retrofit per als endpoints de lots. */
interface LotApiService {

    /** Retorna tots els lots, opcionalment filtrats per estat i/o matèria primera. */
    @GET("lots")
    suspend fun obtenirLots(
        @Query("estat") estat: String? = null,
        @Query("materiaPrimeraId") materiaPrimeraId: Long? = null
    ): Response<List<LotDto>>

    /** Retorna el detall d'un lot per id. */
    @GET("lots/{id}")
    suspend fun obtenirLot(@Path("id") id: Long): Response<LotDto>

    /** Inicia un lot (EN_ESTOC → OBERT). */
    @POST("lots/{id}/iniciar")
    suspend fun iniciarLot(@Path("id") id: Long): Response<LotDto>

    /** Finalitza un lot (OBERT → ACABAT). */
    @POST("lots/{id}/finalitzar")
    suspend fun finalitzarLot(@Path("id") id: Long): Response<LotDto>
}