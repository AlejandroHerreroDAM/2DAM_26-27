package com.example.examenrecycleralejandro.ui.main

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.examenrecycleralejandro.R
import com.example.examenrecycleralejandro.databinding.ActivityMainBinding
import com.example.examenrecycleralejandro.di.AppModule
import com.example.examenrecycleralejandro.domain.model.Alumno
import kotlin.getValue

class MainActivity : AppCompatActivity() {

    private val binding : ActivityMainBinding by lazy { ActivityMainBinding.inflate(layoutInflater) }

    private val viewModel : MainViewModel by viewModels {MainViewModelFactory(
            AppModule.cargarAlumnosUseCase,
            AppModule.addAlumnoUseCase,
            AppModule.delAlumnoUseCase,
        )
    }

    private lateinit var adapter: AlumnoAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        viewModel.handleCargaLista()

        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        configRecycler()

        observarEstado()

        setupEventos()
    }

    private fun configRecycler() {
        binding.listado.layoutManager = LinearLayoutManager(this)

        adapter = AlumnoAdapter { alumno ->
            viewModel.handleAdd(alumno)
        }
        binding.listado.adapter = adapter

    }

    private fun setupEventos() {

        binding.buttonDeleteAction.setOnClickListener {
            viewModel.handleEliminarUltimo()
        }

        binding.buttonAddAction.setOnClickListener {
            var alumno = Alumno(nombre = "kiko", "garcia", "1ºDAM","23","correo@gmail",true)
            viewModel.handleAdd(alumno)
        }
    }

    private fun observarEstado() {
        viewModel.state.observe(this,{ state ->

            state?.alumnos.let {
                adapter.submitList(state.alumnos)
            }

        })


    }



}