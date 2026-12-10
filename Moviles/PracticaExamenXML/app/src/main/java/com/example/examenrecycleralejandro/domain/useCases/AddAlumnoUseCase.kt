package com.example.examenrecycleralejandro.domain.useCases

import com.example.examenrecycleralejandro.data.Alumnos
import com.example.examenrecycleralejandro.domain.model.Alumno

class AddAlumnoUseCase {

    fun addAlumno(alumno: Alumno) = Alumnos.add(alumno)

}