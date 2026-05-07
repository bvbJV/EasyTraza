package cat.copernic.easytraza.albaraproveidor.data.repository

import cat.copernic.easytraza.albaraproveidor.data.api.AlbaraProveidorApiService
import cat.copernic.easytraza.albaraproveidor.model.AlbaraDesarRequestDto
import cat.copernic.easytraza.albaraproveidor.model.OcrRespostaDto
import cat.copernic.easytraza.model.ProviderResumDto
import cat.copernic.easytraza.model.MaterialPrimeraResumDto
import okhttp3.MultipartBody
import cat.copernic.easytraza.albaraproveidor.model.AlbaraCreatRespostaDto

/**
 * Implementació del repositori que obté les dades del backend via Retrofit.
 *
 * @param apiService servei Retrofit per a les crides a l'API.
 */
class AlbaraProveidorRepositoryImpl(
    private val apiService: AlbaraProveidorApiService
) : AlbaraProveidorRepository {

    /**
     * Crida el backend amb la imatge i encapsula el resultat en un [Result].
     * Retorna [Result.failure] si la resposta HTTP no és 2xx o si hi ha error de xarxa.
     */
    override suspend fun processarOcr(imatge: MultipartBody.Part): Result<OcrRespostaDto> {
        return try {
            val response = apiService.processarOcr(imatge)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error del servidor (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Crida el backend per desar l'albarà i encapsula el resultat en un [Result].
     * Retorna [Result.failure] si la resposta HTTP no és 2xx o si hi ha error de xarxa.
     */
    override suspend fun desarAlbara(request: AlbaraDesarRequestDto): Result<AlbaraCreatRespostaDto> {
        return try {
            val response = apiService.desarAlbara(request)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error del servidor (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun obtenirProveidors(): Result<List<ProviderResumDto>> {
        return try {
            val response = apiService.obtenirProveidors()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error del servidor (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun obtenirMateriesPrimeres(): Result<List<MaterialPrimeraResumDto>> {
        return try {
            val response = apiService.obtenirMateriesPrimeres()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error del servidor (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}