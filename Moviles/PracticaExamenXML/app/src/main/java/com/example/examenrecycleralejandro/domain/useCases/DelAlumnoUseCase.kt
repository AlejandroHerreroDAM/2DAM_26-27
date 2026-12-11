package com.example.examenrecycleralejandro.domain.useCases

import com.example.examenrecycleralejandro.data.Alumnos
import com.example.examenrecycleralejandro.domain.model.Alumno

class DelAlumnoUseCase {
    fun delAlumno(alumno: Alumno) = Alumnos.del(alumno)
}