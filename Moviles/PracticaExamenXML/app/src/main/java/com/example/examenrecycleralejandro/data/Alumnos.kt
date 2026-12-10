package com.example.examenrecycleralejandro.data

import com.example.examenrecycleralejandro.domain.model.Alumno

object Alumnos {

    private val alumnos = mutableListOf(
        Alumno("Lucía","Álvarez García","1º DAM","18 años", "lucia@gmail.com", true),
        Alumno("Marco","Álvarez García","2º ASIR","17 años", "lucia@gmail.com", true),
        Alumno("Sofia","Álvarez García","2º DAM","20 años", "lucia@gmail.com", false),
        Alumno("Daniel","Álvarez García","1º DAM","18 años", "lucia@gmail.com", true),
        Alumno("Pepin","Álvarez García","3º DAM","81 años", "lucia@gmail.com", false),
    )

    fun getLista()= alumnos.toList()

    fun add(alumno: Alumno){
        alumnos.add(alumno)
    }

    fun del(alumno: Alumno){
        alumnos.remove(alumno)
    }



}