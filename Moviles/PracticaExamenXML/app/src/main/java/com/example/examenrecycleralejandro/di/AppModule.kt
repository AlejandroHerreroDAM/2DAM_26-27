package com.example.examenrecycleralejandro.di

import com.example.examenrecycleralejandro.domain.useCases.AddAlumnoUseCase
import com.example.examenrecycleralejandro.domain.useCases.CargarAlumnosUseCase
import com.example.examenrecycleralejandro.domain.useCases.DelAlumnoUseCase

object AppModule {

    val cargarAlumnosUseCase: CargarAlumnosUseCase = CargarAlumnosUseCase()
    val addAlumnoUseCase: AddAlumnoUseCase = AddAlumnoUseCase()
    val delAlumnoUseCase: DelAlumnoUseCase = DelAlumnoUseCase()


}