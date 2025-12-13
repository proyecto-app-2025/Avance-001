package Data

import Entity.Job

// Maneja una lista de empleos en memoria (no guarda en BD, se pierde al cerrar la app).
object JobDataManager : JobManager {

    private var jobList = mutableListOf<Job>()

    // Agrega un empleo a la lista.
    override fun add(job: Job) {
        jobList.add(job)
    }

    // Elimina un empleo por ID.
    override fun remove(id: String) {
        jobList.removeIf { it.ID.trim() == id.trim() }
    }

    // Actualiza un empleo: elimina el anterior por ID y agrega el nuevo.
    override fun update(job: Job) {
        remove(job.ID)
        add(job)
    }

    // Retorna todos los empleos cargados.
    override fun getAll() = jobList

    // Busca un empleo por ID y retorna el primero si existe.
    override fun getById(id: String): Job? {
        val result = jobList.filter { it.ID.trim() == id.trim() }
        return if (result.any()) result[0] else null
    }
}
