package cr.ac.utn.proyectoempleoscr.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Cliente Retrofit para consumir la API desde la app.
object RetrofitClient {

    // URL base del backend (debe terminar en "/").
    private const val BASE_URL = "https://empleos-cr-api.onrender.com/"

    // Instancia de ApiService (se crea una sola vez cuando se usa por primera vez).
    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create()) // JSON <-> Kotlin
            .build()
            .create(ApiService::class.java)
    }
}
