package cr.ac.utn.proyectoempleoscr

import Entity.Job
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import cr.ac.utn.proyectoempleoscr.data.model.JobApi
import cr.ac.utn.proyectoempleoscr.data.remote.RetrofitClient
import cr.ac.utn.proyectoempleoscr.databinding.ActivityMainJobsBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class JobListActivity : AppCompatActivity(), JobListAdapter.OnJobClickListener {

    private lateinit var binding: ActivityMainJobsBinding
    private lateinit var adapter: JobListAdapter

    // Abre MainPostJob y si vuelve con RESULT_OK, recarga la lista.
    private val postJobLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) cargarEmpleosDesdeAPI()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainJobsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        cargarEmpleosDesdeAPI()

        // Si tenés un botón para publicar:
        // binding.btnPublicar.setOnClickListener { abrirPantallaPublicar() }
    }

    private fun setupRecyclerView() {
        adapter = JobListAdapter(this)

        binding.recyclerEmpleos.apply {
            layoutManager = LinearLayoutManager(this@JobListActivity)
            adapter = this@JobListActivity.adapter
            setHasFixedSize(true)
        }
    }

    // Consume GET /empleos, convierte JobApi -> Job y actualiza el RecyclerView.
    private fun cargarEmpleosDesdeAPI() {
        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) { RetrofitClient.api.getEmpleos() }

                if (response.isSuccessful) {
                    val listaApi: List<JobApi> = response.body() ?: emptyList()
                    val listaJobs: List<Job> = listaApi.map { it.toEntityJob() }

                    if (listaJobs.isEmpty()) {
                        Toast.makeText(this@JobListActivity, "No hay empleos disponibles", Toast.LENGTH_SHORT).show()
                    }

                    adapter.itemList = listaJobs
                } else {
                    Toast.makeText(this@JobListActivity, "Error al cargar empleos: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@JobListActivity, "Error de conexión: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                e.printStackTrace()
            }
        }
    }

    // Abre la pantalla para publicar un empleo y refresca al volver.
    private fun abrirPantallaPublicar() {
        postJobLauncher.launch(Intent(this, MainPostJob::class.java))
    }

    // Click en un empleo de la lista (por ahora abre MainPostJob con el ID).
    override fun onItemClicked(job: Job) {
        val intent = Intent(this, MainPostJob::class.java).apply {
            putExtra("EXTRA_JOB_ID", job.ID)
        }
        postJobLauncher.launch(intent)
    }
}
