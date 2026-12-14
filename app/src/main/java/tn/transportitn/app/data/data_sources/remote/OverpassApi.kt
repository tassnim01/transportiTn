package tn.transportitn.app.data.data_sources.remote

import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.Headers
import retrofit2.http.POST
import tn.transportitn.app.data.data_sources.remote.dto.OverpassResponseDto

interface OverpassApi {
    @FormUrlEncoded
    @Headers("User-Agent: TransportiTN/1.0 (projet universitaire)")
    @POST("interpreter")
    suspend fun query(@Field("data") query: String): OverpassResponseDto
}