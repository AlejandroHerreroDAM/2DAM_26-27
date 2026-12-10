package com.example.ejemploformulario.ui.main

import com.example.ejemploformulario.domain.model.Genero
import com.example.ejemploformulario.domain.model.Persona

data class MainState(
    val listaPersonas: List<Persona> = emptyList(),

    val nombreInput: String = "",
    val apellidoInput: String = "",
    val edadInput: String = "",
    val activoInput: Boolean = true,
    val generoInput: Genero? = null,

    val error: String? = null,

)
