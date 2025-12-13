package cr.ac.utn.proyectoempleoscr.data.model

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.google.gson.annotations.SerializedName
import Entity.Job

data class JobApi(
    @SerializedName("id") val id: String = "",
    @SerializedName("puesto") val puesto: String = "",
    @SerializedName("nombreEmpresa") val nombreEmpresa: String = "",
    @SerializedName("ubicacion") val ubicacion: String = "",
    @SerializedName("modalidad") val modalidad: String = "Presencial",
    @SerializedName("jornadaLaboral") val jornadaLaboral: String = "Tiempo completo",
    @SerializedName("descripcion") val descripcion: String = "",
    @SerializedName("requisitos") val requisitos: String = "",
    @SerializedName("numeroTelefono") val numeroTelefono: String = "",
    @SerializedName("correo") val correo: String = "",
    @SerializedName("salario") val salario: String = "No especificado"
) {
    fun toEntityJob(): Job {
        val bitmapVacio = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)

        return Job(
            id = this.id,
            puesto = this.puesto,
            nombreEmpresa = this.nombreEmpresa,
            ubicacion = this.ubicacion,
            modalidad = this.modalidad,
            jornadaLaboral = this.jornadaLaboral,
            descripcion = this.descripcion,
            requisitos = this.requisitos,
            logoEmpresa = bitmapVacio,
            numeroTelefono = this.numeroTelefono,
            correo = this.correo
        )
    }
}