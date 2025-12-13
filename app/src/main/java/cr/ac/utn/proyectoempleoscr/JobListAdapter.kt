package cr.ac.utn.proyectoempleoscr

import Entity.Job
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class JobListAdapter(
    private val listener: OnJobClickListener
) : RecyclerView.Adapter<JobListAdapter.CustomViewHolder>() {

    // Lista que usa el RecyclerView. Al actualizarla, se refresca la vista.
    var itemList: List<Job> = emptyList()
        set(value) {
            field = value
            notifyDataSetChanged()
        }

    interface OnJobClickListener {
        fun onItemClicked(job: Job)
    }

    class CustomViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        private val imgLogo: ImageView = view.findViewById(R.id.imgLogo_recycler)
        private val txtPosition: TextView = view.findViewById(R.id.txtPosition_recycler)
        private val txtJobID: TextView = view.findViewById(R.id.txtID_recycler)
        private val txtModalidadJornada: TextView = view.findViewById(R.id.txtModalidadJornada)
        private val txtResumen: TextView = view.findViewById(R.id.txtResumen)

        // Asigna los valores del empleo al layout de cada item y configura el click.
        fun bind(item: Job, clickListener: OnJobClickListener) {
            txtPosition.text = item.Puesto
            txtJobID.text = item.ID
            txtModalidadJornada.text = "${item.Modalidad} · ${item.JornadaLaboral}"
            txtResumen.text = item.Descripcion

            // Muestra el logo (en tu caso, por defecto llega un bitmap “vacío”).
            imgLogo.setImageBitmap(item.LogoEmpresa)

            itemView.setOnClickListener { clickListener.onItemClicked(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CustomViewHolder {
        val itemView = LayoutInflater.from(parent.context)
            .inflate(R.layout.activity_item_job, parent, false)
        return CustomViewHolder(itemView)
    }

    override fun onBindViewHolder(holder: CustomViewHolder, position: Int) {
        holder.bind(itemList[position], listener)
    }

    override fun getItemCount(): Int = itemList.size
}
