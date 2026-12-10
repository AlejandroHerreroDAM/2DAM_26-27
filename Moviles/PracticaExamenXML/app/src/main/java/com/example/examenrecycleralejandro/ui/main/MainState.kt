package com.example.examenrecycleralejandro.ui.main

import com.example.examenrecycleralejandro.domain.model.Alumno


data class MainState(
    val alumnos : List<Alumno>,
    val error : String? = null,
)
