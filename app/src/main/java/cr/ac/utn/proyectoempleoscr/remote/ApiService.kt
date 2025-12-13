package cr.ac.utn.proyectoempleoscr.data.remote

import cr.ac.utn.proyectoempleoscr.data.model.JobApi
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/**
 * ApiService
 *
 * Interfaz de Retrofit con las rutas principales de la API de Empleos CR.
 * La base URL se configura en RetrofitClient.
 */
interface ApiService {

    /** GET /empleos -> Lista empleos activos */
    @GET("empleos")
    suspend fun getEmpleos(): Response<List<JobApi>>

    /** GET /empleos/{id} -> Obtiene un empleo por id */
    @GET("empleos/{id}")
    suspend fun getEmpleoById(@Path("id") id: String): Response<JobApi>

    /** POST /empleos -> Publica un empleo */
    @POST("empleos")
    suspend fun createJob(@Body job: JobApi): Response<JobApi>

    /**
     * PUT /empleos/{id} -> Actualiza un empleo.
     * El backend mantiene el id y la fechaPublicacion.
     */
    @PUT("empleos/{id}")
    suspend fun updateJob(
        @Path("id") id: String,
        @Body job: JobApi
    ): Response<JobApi>

    /**
     * DELETE /empleos/{id} -> Eliminación lógica (activo=false).
     * Devuelve un mensaje en el formato { "message": "..." }.
     */
    @DELETE("empleos/{id}")
    suspend fun deleteJob(@Path("id") id: String)
}
