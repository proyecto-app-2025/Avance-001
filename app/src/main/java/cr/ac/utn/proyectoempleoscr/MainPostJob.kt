package cr.ac.utn.proyectoempleoscr

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.material.textfield.TextInputEditText
import cr.ac.utn.proyectoempleoscr.data.model.JobApi
import cr.ac.utn.proyectoempleoscr.data.remote.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainPostJob : AppCompatActivity() {

    private lateinit var inputPosition: TextInputEditText
    private lateinit var inputCompany: TextInputEditText
    private lateinit var inputUbi: TextInputEditText
    private lateinit var inputModality: TextInputEditText
    private lateinit var inputJornada: AutoCompleteTextView
    private lateinit var inputDescription: TextInputEditText
    private lateinit var inputRequirements: TextInputEditText
    private lateinit var inputPhone: TextInputEditText
    private lateinit var inputEmail: TextInputEditText
    private lateinit var imgLogo: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main_post_job)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        inputPosition = findViewById(R.id.inputPosition)
        inputCompany = findViewById(R.id.inputCompany)
        inputUbi = findViewById(R.id.inputUbi)
        inputModality = findViewById(R.id.inputModality)
        inputJornada = findViewById(R.id.inputJornada)
        inputDescription = findViewById(R.id.inputDescription)
        inputRequirements = findViewById(R.id.inputRequirements)
        inputPhone = findViewById(R.id.inputPhone)
        inputEmail = findViewById(R.id.inputEmail)
        imgLogo = findViewById(R.id.imgLogo)

        val jornadas = listOf("Tiempo completo", "Medio tiempo", "Por horas", "Temporal")
        inputJornada.setAdapter(ArrayAdapter(this, android.R.layout.simple_list_item_1, jornadas))

        findViewById<ImageButton>(R.id.btnSelectLogo).setOnClickListener { takePhoto() }

        // Importante: NO abrir otra Activity aquí, solo cerrar y volver
        findViewById<ImageButton>(R.id.btnVolver).setOnClickListener {
            setResult(RESULT_CANCELED)
            finish()
        }

        findViewById<Button>(R.id.btnCancelar).setOnClickListener {
            setResult(RESULT_CANCELED)
            finish()
        }

        findViewById<Button>(R.id.btnPublish).setOnClickListener { publicarEmpleo() }
    }

    private fun publicarEmpleo() {
        val puesto = inputPosition.text.toString().trim()
        val empresa = inputCompany.text.toString().trim()
        val ubicacion = inputUbi.text.toString().trim()
        val modalidad = inputModality.text.toString().trim()
        val jornada = inputJornada.text.toString().trim()
        val descripcion = inputDescription.text.toString().trim()
        val requisitos = inputRequirements.text.toString().trim()
        val telefono = inputPhone.text.toString().trim()
        val correo = inputEmail.text.toString().trim()

        if (puesto.isEmpty() || empresa.isEmpty() || ubicacion.isEmpty() || descripcion.isEmpty() || imgLogo.drawable == null) {
            Toast.makeText(this, "Completa los campos obligatorios y agrega un logo", Toast.LENGTH_LONG).show()
            return
        }

        val nuevoEmpleo = JobApi(
            puesto = puesto,
            nombreEmpresa = empresa,
            ubicacion = ubicacion,
            modalidad = modalidad.ifEmpty { "Presencial" },
            jornadaLaboral = jornada.ifEmpty { "Tiempo completo" },
            descripcion = descripcion,
            requisitos = requisitos,
            numeroTelefono = telefono,
            correo = correo,
            salario = "No especificado"
        )

        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    RetrofitClient.api.createJob(nuevoEmpleo)
                }

                if (response.isSuccessful) {
                    Toast.makeText(this@MainPostJob, "¡Empleo publicado con éxito!", Toast.LENGTH_LONG).show()

                    // Esto es lo que activa el refresco en MainJobs
                    setResult(RESULT_OK, Intent().apply {
                        putExtra("CREATED_JOB_ID", response.body()?.id ?: "")
                    })
                    finish()
                } else {
                    Toast.makeText(
                        this@MainPostJob,
                        "Error del servidor (${response.code()})",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@MainPostJob, "Sin conexión: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private val cameraPreviewLauncher =
        registerForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
            bitmap?.let { imgLogo.setImageBitmap(it) }
        }

    private fun takePhoto() {
        cameraPreviewLauncher.launch(null)
    }
}
