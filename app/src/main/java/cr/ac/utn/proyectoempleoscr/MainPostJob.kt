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
import com.google.android.material.textfield.TextInputEditText
import cr.ac.utn.proyectoempleoscr.data.model.JobApi
import cr.ac.utn.proyectoempleoscr.data.remote.RetrofitClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainPostJob : AppCompatActivity() {

    // Campos del formulario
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

        // Ajuste de padding con barras del sistema
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Referencias a views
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

        // Dropdown de jornada
        val jornadas = listOf("Tiempo completo", "Medio tiempo", "Por horas", "Temporal")
        inputJornada.setAdapter(ArrayAdapter(this, android.R.layout.simple_list_item_1, jornadas))

        // Acciones de botones
        findViewById<ImageButton>(R.id.btnSelectLogo).setOnClickListener { takePhoto() }

        // Volver/Cancelar: regresan a la pantalla anterior (sin abrir otra Activity)
        findViewById<ImageButton>(R.id.btnVolver).setOnClickListener { finish() }
        findViewById<Button>(R.id.btnCancelar).setOnClickListener { finish() }

        // Publicar
        findViewById<Button>(R.id.btnPublish).setOnClickListener { publicarEmpleo() }
    }

    // Envía el empleo al backend (POST /empleos). Si todo sale bien, devuelve RESULT_OK para refrescar el listado.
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
            salario = "No especificado",
        )

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = RetrofitClient.api.createJob(nuevoEmpleo)

                if (response.isSuccessful) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(this@MainPostJob, "¡Empleo publicado con éxito!", Toast.LENGTH_LONG).show()

                        // Esto hace que JobListActivity recargue cuando vuelva
                        setResult(RESULT_OK, Intent().apply {
                            putExtra("CREATED_JOB_ID", response.body()?.id ?: "")
                        })
                        finish()
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(this@MainPostJob, "Error del servidor", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@MainPostJob, "Sin conexión: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    // Cámara: toma una foto rápida y la coloca en el ImageView
    private val cameraPreviewLauncher =
        registerForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
            bitmap?.let { imgLogo.setImageBitmap(it) }
        }

    private fun takePhoto() {
        cameraPreviewLauncher.launch(null)
    }
}
