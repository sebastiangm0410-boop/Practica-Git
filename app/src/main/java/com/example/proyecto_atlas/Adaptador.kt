package com.example.proyecto_atlas


import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
//-----------------------------------------------------------
//    Adaptador del RecyclerView
//    Es la clase que hace de puente entre la vista
//    (el Recyclerview) y los datos
//
//-------------------------------------------------

class Adaptador(private var mLista:List<Tareas>,
                private val mContext: Context, private val clickListener: (Tareas) -> Unit)
    : RecyclerView.Adapter<com.example.proyecto_atlas.Adaptador.viewHolder>() {

    /**
     * El layout manager invoca este método para renderizar cada elemento
     */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): viewHolder {
        val layoutInflater = LayoutInflater.from(mContext)
        return viewHolder(layoutInflater.inflate(R.layout.celda_prototipo, parent, false))
    }

    /**
     * Este método asigna valores para cada elemento de la lista
     *
     * @param holder   Vincular los datos del cursor al ViewHolder
     * @param position La posición de los datos en la lista
     */
    override fun onBindViewHolder(holder: viewHolder, position: Int) {
        holder.bind(mLista[position], mContext, clickListener)
    }

    /**
     * El método getItemCount() Cantidad de elementos del RecyclerView
     */
    override fun getItemCount(): Int = mLista.size

    /**
     * Cuando los datos cambian, este método actualiza la lista de
     * Productos y notifica al adaptador usar estos nuevos valores
     */
    fun setTask(lista: List<Tareas>){
        mLista = lista
        notifyDataSetChanged()
    }

    fun getTasks(): List<Tareas> = mLista

    /*
     * Clase interna para obtener las referencias de los TextView
     * de la celda_prototipo(CardView) en variables y asignarles
     * los valores que les corresponden de la lista
     */

    class viewHolder (itemView: View) :RecyclerView.ViewHolder(itemView) {
        // Obtenemos las referencias de los TextView de la
        // celda_prototipo
        val titulo: TextView = itemView.findViewById(R.id.txtnomTar)
        val subTitulo: TextView = itemView.findViewById(R.id.txtDescrip)
        val subsubTitulo: TextView = itemView.findViewById(R.id.cveProyecto)
        val subsubsubTitulo: TextView = itemView.findViewById(R.id.txtFechalim)

        val subUsuario : TextView = itemView.findViewById(R.id.txtUsuario)
        val iv : ImageView = itemView.findViewById<ImageView>(R.id.ivimg)
        // Vinculamos los valores de la lista Producto el evento
        // setOnClickListener que se corresponda con cada registro
        // de la Lista del RecyclerView
        fun bind (Tar: Tareas, context: Context, clickListener: (Tareas) -> Unit){
            //Asigna los valores a los elementos de la
             //celda_prototipo
            if (Tar.idtar == 1) iv.setImageResource(R.drawable.appmovil)
            if (Tar.idtar == 2) iv.setImageResource(R.drawable.ss)
            titulo.text = Tar.titulo.toString()
            subTitulo.text = Tar.descripcion_tarea.toString()
            subsubTitulo.text = Tar.idpro.toString()
            subsubsubTitulo.text = Tar.fecha_lim.toString()
            subUsuario.text = Tar.idusr.toString()

            itemView.setOnClickListener{ clickListener(Tar)}
        }
    } // fin de la clase viewHolder
} // Fin de la clase Adapter
