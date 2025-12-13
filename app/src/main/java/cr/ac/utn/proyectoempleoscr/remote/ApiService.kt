package cr.ac.utn.proyectoempleoscr.data.remote

import cr.ac.utn.proyectoempleoscr.data.model.JobApi
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ApiService {
    @GET("empleos")
    suspend fun getEmpleos(): Response<List<JobApi>>

    @POST("empleos")
    suspend fun createJob(@Body job: JobApi): Response<JobApi>
}