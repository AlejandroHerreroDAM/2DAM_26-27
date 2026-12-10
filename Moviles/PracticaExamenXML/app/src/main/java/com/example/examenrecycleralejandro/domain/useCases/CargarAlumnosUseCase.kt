package com.example.examenrecycleralejandro.domain.useCases

import com.example.examenrecycleralejandro.data.Alumnos

class CargarAlumnosUseCase {

    fun cargarLista() = Alumnos.getLista()

}