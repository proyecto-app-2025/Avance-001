package Interface

import Entity.Job

// Listener para manejar el click de un item del RecyclerView.
// La Activity/Fragment lo implementa y el Adapter lo llama cuando el usuario toca un empleo.
interface OnItemClickListener {
    fun onItemClicked(job: Job)
}
