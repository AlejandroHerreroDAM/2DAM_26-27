package com.example.examenrecycleralejandro.ui.main

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.examenrecycleralejandro.domain.model.Alumno
import com.example.examenrecycleralejandro.domain.useCases.AddAlumnoUseCase
import com.example.examenrecycleralejandro.domain.useCases.CargarAlumnosUseCase
import com.example.examenrecycleralejandro.domain.useCases.DelAlumnoUseCase

class MainViewModel(
    private val addAlumnoUseCase: AddAlumnoUseCase,
    private val delAlumnoUseCase: DelAlumnoUseCase,
    private val cargarAlumnosUseCase: CargarAlumnosUseCase,
) : ViewModel() {
    private val _state = MutableLiveData<MainState>(MainState(listOf()))
    val state: LiveData<MainState> = _state

    init {
        handleCargaLista()
    }

    fun handleCargaLista() {
        _state.value = _state.value?.copy(alumnos = cargarAlumnosUseCase.cargarLista())
    }

    fun handleAdd(alumno: Alumno) {

        try {
            addAlumnoUseCase.addAlumno(alumno)
            _state.value = _state.value?.copy(alumnos = cargarAlumnosUseCase.cargarLista())
        } catch (e: Exception) {
            _state.value = _state.value?.copy(error = e.message)
        }

    }

    fun handleEliminarUltimo() {
        val listaActual = _state.value?.alumnos ?: emptyList()

        if (listaActual.isNotEmpty()) {
            val nuevaLista = listaActual.dropLast(1)
            _state.value = _state.value?.copy(alumnos = nuevaLista)
        }
    }
}

class MainViewModelFactory(
    val cargarAlumnosUseCase: CargarAlumnosUseCase,
    val addAlumnoUseCase: AddAlumnoUseCase,
    val delAlumnoUseCase: DelAlumnoUseCase,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST") return MainViewModel(
                addAlumnoUseCase,
                delAlumnoUseCase,
                cargarAlumnosUseCase,
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }

}
