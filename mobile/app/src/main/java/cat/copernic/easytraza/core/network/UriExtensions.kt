package cat.copernic.easytraza.core.network

import android.content.Context
import android.net.Uri
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

/**
 * Converteix un [Uri] en un [MultipartBody.Part] per a l'enviament multipart.
 * Compatible amb URIs de galeria i de càmera.
 *
 * @param context context per accedir al ContentResolver.
 * @param partName nom del camp multipart (per defecte `"imatge"`).
 * @return la part multipart llesta per enviar amb Retrofit.
 */
fun Uri.toMultipartPart(context: Context, partName: String = "imatge"): MultipartBody.Part {
    val bytes = context.contentResolver.openInputStream(this)!!.use { it.readBytes() }
    val requestBody = bytes.toRequestBody("image/jpeg".toMediaTypeOrNull())
    val fileName = "imatge_${System.currentTimeMillis()}.jpg"
    return MultipartBody.Part.createFormData(partName, fileName, requestBody)
}