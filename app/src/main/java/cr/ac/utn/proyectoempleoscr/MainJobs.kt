package cr.ac.utn.proyectoempleoscr

import Entity.Job
import Util.Util
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import cr.ac.utn.proyectoempleoscr.data.model.JobApi
import cr.ac.utn.proyectoempleoscr.data.remote.RetrofitClient
import cr.ac.utn.proyectoempleoscr.databinding.ActivityMainJobsBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainJobs : AppCompatActivity(), JobListAdapter.OnJobClickListener {

    private lateinit var binding: ActivityMainJobsBinding
    private lateinit var adapter: JobListAdapter

    // Abre MainPostJob y al volver, si publicó OK, recarga el listado
    private val postJobLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                cargarEmpleosDesdeAPI()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityMainJobsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupRecyclerView()
        cargarEmpleosDesdeAPI()

        // Publicar: IMPORTANTE abrir con launcher (no con Util.openActivity)
        binding.btnPublish.setOnClickListener {
            postJobLauncher.launch(Intent(this, MainPostJob::class.java))
        }

        // Volver
        binding.btnVolver.setOnClickListener {
            Util.openActivity(this, MainActivity::class.java)
        }

        // Perfil
        binding.btnCreateProfile.setOnClickListener {
            Util.openActivity(this, ProfileActivity::class.java)
        }
    }

    private fun setupRecyclerView() {
        adapter = JobListAdapter(this)

        binding.recyclerEmpleos.apply {
            layoutManager = LinearLayoutManager(this@MainJobs)
            adapter = this@MainJobs.adapter
            setHasFixedSize(true)
        }
    }

    private fun cargarEmpleosDesdeAPI() {
        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    RetrofitClient.api.getEmpleos()
                }

                if (response.isSuccessful) {
                    val listaApi: List<JobApi> = response.body() ?: emptyList()
                    val listaJobs: List<Job> = listaApi.map { it.toEntityJob() }

                    adapter.itemList = listaJobs

                    if (listaJobs.isEmpty()) {
                        Toast.makeText(this@MainJobs, "No hay empleos disponibles", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(
                        this@MainJobs,
                        "Error al cargar empleos: ${response.code()}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@MainJobs,
                    "Error de conexión: ${e.localizedMessage}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    override fun onItemClicked(job: Job) {
        Toast.makeText(this, "Empleo: ${job.ID}", Toast.LENGTH_SHORT).show()
    }
}
