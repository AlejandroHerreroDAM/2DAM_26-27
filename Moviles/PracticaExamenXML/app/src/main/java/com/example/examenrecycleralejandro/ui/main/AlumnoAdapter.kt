package com.example.examenrecycleralejandro.ui.main

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.examenrecycleralejandro.R
import com.example.examenrecycleralejandro.databinding.ItemAlumnoBinding
import com.example.examenrecycleralejandro.domain.model.Alumno

class AlumnoAdapter(
    val onClick: (Alumno) -> Unit,
) : ListAdapter<Alumno, AlumnoAdapter.AlumnoViewHolder>(AlumnoDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AlumnoViewHolder {
        val binding = ItemAlumnoBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return AlumnoViewHolder(binding, onClick)
    }

    override fun onBindViewHolder(
        holder: AlumnoViewHolder,
        position: Int
    ) {
        holder.bind(getItem(position))
    }


    class AlumnoViewHolder(
        private val binding: ItemAlumnoBinding,
        private val onClickDelete: (Alumno) -> Unit,

        ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(alumno: Alumno) {

            with(binding) {
                tvNombreAlumno.text = alumno.nombre
                tvApellidosAlumno.text = alumno.apellidos
                tvCursoAlumno.text = alumno.curso
                tvEdadAlumno.text = alumno.edad
                tvCorreoAlumno.text = alumno.email

                root.setOnClickListener {
                    onClickDelete(alumno)
                }
            }
        }
    }

}


class AlumnoDiffCallback : DiffUtil.ItemCallback<Alumno>() {
    override fun areItemsTheSame(oldItem: Alumno, newItem: Alumno): Boolean =
        oldItem.nombre == newItem.nombre


    override fun areContentsTheSame(oldItem: Alumno, newItem: Alumno): Boolean =
        oldItem == newItem
}